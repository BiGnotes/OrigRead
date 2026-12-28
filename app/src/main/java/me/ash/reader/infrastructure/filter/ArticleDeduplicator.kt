package me.ash.reader.infrastructure.filter

import me.ash.reader.domain.model.article.Article

/**
 * 跨订阅源重复文章判定。
 *
 * 同一篇文章被多个源收录时（例如 36 氪「最新」与栏目源重叠），FreshRSS 会为每个源
 * 保存一条独立记录，同步到本地后链接相同但 id、feedId 不同。本工具按规范化链接
 * 判定重复，链接为空时退化为标题 + 发布时间。
 *
 * 列表分页查询层（ArticlePagingQueries / ArticleSearchQueries）用 SQL NOT EXISTS
 * 做精确链接去重并按 未读 > 收藏 > 正文更长 > 最新 保留一条；本类在展示层再兜底
 * 处理链接仅差跟踪参数等 SQL 难以规范化的情况。
 *
 * 正文长度排在未读/收藏之后：已读全文不压过未读摘要，避免未读文章被藏掉；
 * 同为未读（36 氪多源的典型场景）时全文胜出，一句话摘要被隐藏。
 */
object ArticleDeduplicator {

    private val trackingParams = setOf(
        "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
        "fbclid", "gclid", "spm", "from", "ref", "source",
    )

    /** 去掉跟踪参数、fragment 与尾斜杠，统一 scheme/host 大小写。 */
    fun normalizeLink(link: String): String {
        val trimmed = link.trim()
        if (trimmed.isEmpty()) return ""
        val noFragment = trimmed.substringBefore('#')
        val base = noFragment.substringBefore('?')
        val query = noFragment.substringAfter('?', "")
        val keptParams = query.split('&')
            .filter { it.isNotEmpty() }
            .filter { param ->
                val name = param.substringBefore('=').lowercase()
                name !in trackingParams && !name.startsWith("utm_")
            }
            .sorted()
        val normalizedBase = base.trimEnd('/').let { url ->
            val schemeEnd = url.indexOf("://")
            if (schemeEnd < 0) url
            else {
                val scheme = url.substring(0, schemeEnd).lowercase()
                val rest = url.substring(schemeEnd + 3)
                val host = rest.substringBefore('/').lowercase().removePrefix("www.")
                val path = rest.substringAfter('/', "")
                if (path.isEmpty()) "$scheme://$host" else "$scheme://$host/$path"
            }
        }
        return if (keptParams.isEmpty()) normalizedBase
        else normalizedBase + "?" + keptParams.joinToString("&")
    }

    /** 重复判定键；链接与标题都为空时返回 null，表示不参与去重。 */
    fun dedupKey(article: Article): String? {
        val link = normalizeLink(article.link)
        if (link.isNotEmpty()) return "link:$link"
        val title = article.title.trim()
        if (title.isEmpty()) return null
        return "title:$title|${article.date.time}"
    }

    /** 对完整列表去重，每组重复只保留优先级最高的一条，顺序保持首次出现位置。 */
    fun dedupe(articles: List<Article>): List<Article> {
        val bestByKey = LinkedHashMap<String, Article>()
        val passthrough = mutableListOf<Article>()
        for (article in articles) {
            val key = dedupKey(article)
            if (key == null) {
                passthrough += article
                continue
            }
            val existing = bestByKey[key]
            if (existing == null || isBetter(article, existing)) {
                bestByKey[key] = article
            }
        }
        val keptIds = bestByKey.values.map { it.id }.toSet()
        return articles.filter { it in passthrough || it.id in keptIds }
    }

    /** 正文字段长度；fullContent 已弃用且与 rawDescription 相同，取较大值兜底。 */
    fun contentLength(article: Article): Int =
        maxOf(article.rawDescription.length, article.fullContent?.length ?: 0)

    private fun isBetter(candidate: Article, existing: Article): Boolean {
        if (candidate.isUnread != existing.isUnread) return candidate.isUnread
        if (candidate.isStarred != existing.isStarred) return candidate.isStarred
        val candidateLength = contentLength(candidate)
        val existingLength = contentLength(existing)
        if (candidateLength != existingLength) return candidateLength > existingLength
        if (candidate.date.time != existing.date.time) {
            return candidate.date.time > existing.date.time
        }
        return candidate.id > existing.id
    }

    /**
     * 分页流式去重器：一代 PagingData 内先到先得，无法替换已发出的条目。
     * SQL 层已按 未读 > 收藏 > 正文更长 > 最新 选出精确链接重复的保留者，
     * 这里只拦截规范化后才相同的链接变体；这类变体若摘要副本先到，仍会先显示
     * 摘要——属于兜底层的已知限制，精确链接（36 氪多源的常态）不受影响。
     * 每代 PagingData 必须新建实例。
     */
    class Stream {
        private val seen = HashSet<String>()

        fun accept(article: Article): Boolean {
            val key = dedupKey(article) ?: return true
            return seen.add(key)
        }
    }
}
