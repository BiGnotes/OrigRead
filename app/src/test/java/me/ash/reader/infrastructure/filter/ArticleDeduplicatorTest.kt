package me.ash.reader.infrastructure.filter

import java.util.Date
import me.ash.reader.domain.model.article.Article
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticleDeduplicatorTest {

    @Test
    fun `normalizeLink strips tracking params fragment and trailing slash`() {
        assertEquals(
            "https://36kr.com/p/123",
            ArticleDeduplicator.normalizeLink(
                "https://www.36kr.com/p/123/?utm_source=rss&spm=a1#section"
            ),
        )
        assertEquals(
            "https://example.com/a?id=1&x=2",
            ArticleDeduplicator.normalizeLink("HTTPS://Example.com/a?x=2&utm_medium=m&id=1"),
        )
        assertEquals("", ArticleDeduplicator.normalizeLink("  "))
    }

    @Test
    fun `dedupe keeps unread copy over read copy across feeds`() {
        val read = article(id = "a", feedId = "latest", isUnread = false)
        val unread = article(id = "b", feedId = "ai", isUnread = true)

        val result = ArticleDeduplicator.dedupe(listOf(read, unread))

        assertEquals(listOf("b"), result.map { it.id })
    }

    @Test
    fun `dedupe keeps starred then newest copy`() {
        val plain = article(id = "a", feedId = "latest", isStarred = false)
        val starred = article(id = "b", feedId = "ai", isStarred = true)
        assertEquals(
            listOf("b"),
            ArticleDeduplicator.dedupe(listOf(plain, starred)).map { it.id },
        )

        val older = article(id = "c", feedId = "latest", date = 1_000L)
        val newer = article(id = "d", feedId = "ai", date = 2_000L)
        assertEquals(
            listOf("d"),
            ArticleDeduplicator.dedupe(listOf(older, newer)).map { it.id },
        )
    }

    @Test
    fun `dedupe keeps full text copy over one sentence summary when both unread`() {
        val summary = article(
            id = "a", feedId = "latest", isUnread = true,
            rawDescription = "一句话摘要。",
        )
        val fullText = article(
            id = "b", feedId = "ai", isUnread = true,
            rawDescription = "全文".repeat(500),
        )

        // 摘要先到也不能胜出
        assertEquals(
            listOf("b"),
            ArticleDeduplicator.dedupe(listOf(summary, fullText)).map { it.id },
        )
        assertEquals(
            listOf("b"),
            ArticleDeduplicator.dedupe(listOf(fullText, summary)).map { it.id },
        )
    }

    @Test
    fun `dedupe keeps unread summary over read full text`() {
        val readFullText = article(
            id = "a", feedId = "latest", isUnread = false,
            rawDescription = "全文".repeat(500),
        )
        val unreadSummary = article(
            id = "b", feedId = "ai", isUnread = true,
            rawDescription = "一句话摘要。",
        )

        assertEquals(
            listOf("b"),
            ArticleDeduplicator.dedupe(listOf(readFullText, unreadSummary)).map { it.id },
        )
    }

    @Test
    fun `dedupe falls back to title and date when link is empty`() {
        val first = article(id = "a", feedId = "latest", link = "", title = "同一标题")
        val second = article(id = "b", feedId = "ai", link = "", title = "同一标题")
        val otherDate = article(id = "c", feedId = "ai", link = "", title = "同一标题", date = 9_999L)

        val result = ArticleDeduplicator.dedupe(listOf(first, second, otherDate))

        assertEquals(2, result.size)
    }

    @Test
    fun `dedupe keeps distinct articles and articles without identity`() {
        val one = article(id = "a", feedId = "latest", link = "https://example.com/1")
        val two = article(id = "b", feedId = "ai", link = "https://example.com/2")
        val anonymous = article(id = "c", feedId = "ai", link = "", title = "")

        val result = ArticleDeduplicator.dedupe(listOf(one, two, anonymous))

        assertEquals(listOf("a", "b", "c"), result.map { it.id })
    }

    @Test
    fun `stream accepts first copy and rejects tracking-param variants`() {
        val stream = ArticleDeduplicator.Stream()
        assertTrue(stream.accept(article(id = "a", feedId = "latest")))
        assertFalse(
            stream.accept(
                article(
                    id = "b",
                    feedId = "ai",
                    link = "https://36kr.com/p/123?utm_campaign=x",
                )
            )
        )
        assertTrue(
            stream.accept(article(id = "c", feedId = "ai", link = "https://36kr.com/p/456"))
        )
    }

    private fun article(
        id: String,
        feedId: String,
        link: String = "https://36kr.com/p/123",
        title: String = "标题",
        date: Long = 1_700_000_000_000L,
        isUnread: Boolean = true,
        isStarred: Boolean = false,
        rawDescription: String = "",
    ): Article =
        Article(
            id = id,
            date = Date(date),
            title = title,
            author = null,
            rawDescription = rawDescription,
            shortDescription = "",
            link = link,
            feedId = feedId,
            accountId = 1,
            isUnread = isUnread,
            isStarred = isStarred,
            isReadLater = false,
            updateAt = Date(date),
        )
}
