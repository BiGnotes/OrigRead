package me.ash.reader.domain.repository

import androidx.paging.PagingSource
import androidx.room.Query
import androidx.room.RewriteQueriesToDropUnusedColumns
import androidx.room.Transaction
import me.ash.reader.domain.model.article.ArticleWithFeed

/** 文章列表分页查询，保持原有排序和关联加载范围。 */
interface ArticlePagingQueries {

    @Transaction
    @Query(
        """
        SELECT a.* FROM article AS a
        WHERE a.accountId = :accountId
        AND (:hideDuplicates = 0 OR NOT EXISTS (
            SELECT 1 FROM article AS d
            WHERE d.accountId = a.accountId
            AND d.id != a.id
            AND (
                (a.link != '' AND d.link = a.link)
                OR (a.link = '' AND d.link = '' AND d.title = a.title AND d.date = a.date)
            )
            AND (
                d.isUnread > a.isUnread
                OR (d.isUnread = a.isUnread AND d.isStarred > a.isStarred)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) > MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))))
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date > a.date)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date = a.date AND d.id > a.id)
            )
        ))
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN a.date END ASC,
            CASE WHEN :sortAscending = 0 THEN a.date END DESC
        """
    )
    fun queryArticleWithFeedWhenIsAll(
        accountId: Int, sortAscending: Boolean = false, hideDuplicates: Boolean = true
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @Query(
        """
        SELECT a.* FROM article AS a
        WHERE a.isStarred = :isStarred
        AND a.accountId = :accountId
        AND (:hideDuplicates = 0 OR NOT EXISTS (
            SELECT 1 FROM article AS d
            WHERE d.accountId = a.accountId
            AND d.id != a.id
            AND d.isStarred = :isStarred
            AND (
                (a.link != '' AND d.link = a.link)
                OR (a.link = '' AND d.link = '' AND d.title = a.title AND d.date = a.date)
            )
            AND (
                d.isUnread > a.isUnread
                OR (d.isUnread = a.isUnread AND d.isStarred > a.isStarred)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) > MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))))
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date > a.date)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date = a.date AND d.id > a.id)
            )
        ))
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN a.date END ASC,
            CASE WHEN :sortAscending = 0 THEN a.date END DESC
        """
    )
    fun queryArticleWithFeedWhenIsStarred(
        accountId: Int, isStarred: Boolean, sortAscending: Boolean = false, hideDuplicates: Boolean = true
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @Query(
        """
        SELECT a.* FROM article AS a
        WHERE a.isUnread = :isUnread
        AND a.accountId = :accountId
        AND (:hideDuplicates = 0 OR NOT EXISTS (
            SELECT 1 FROM article AS d
            WHERE d.accountId = a.accountId
            AND d.id != a.id
            AND d.isUnread = :isUnread
            AND (
                (a.link != '' AND d.link = a.link)
                OR (a.link = '' AND d.link = '' AND d.title = a.title AND d.date = a.date)
            )
            AND (
                d.isUnread > a.isUnread
                OR (d.isUnread = a.isUnread AND d.isStarred > a.isStarred)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) > MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))))
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date > a.date)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date = a.date AND d.id > a.id)
            )
        ))
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN a.date END ASC,
            CASE WHEN :sortAscending = 0 THEN a.date END DESC
        """
    )
    fun queryArticleWithFeedWhenIsUnread(
        accountId: Int, isUnread: Boolean, sortAscending: Boolean = false, hideDuplicates: Boolean = true
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @RewriteQueriesToDropUnusedColumns
    @Query(
        """
        SELECT a.id, a.date, a.title, a.author, a.rawDescription,
        a.shortDescription, a.fullContent, a.img, a.link, a.feedId,
        a.accountId, a.isUnread, a.isStarred, a.isReadLater, a.updateAt
        FROM article AS a
        LEFT JOIN feed AS b ON b.id = a.feedId
        LEFT JOIN `group` AS c ON c.id = b.groupId
        WHERE c.id = :groupId
        AND a.accountId = :accountId
        AND (:hideDuplicates = 0 OR NOT EXISTS (
            SELECT 1 FROM article AS d
            WHERE d.accountId = a.accountId
            AND d.id != a.id
            AND d.feedId IN (SELECT id FROM feed WHERE groupId = :groupId)
            AND (
                (a.link != '' AND d.link = a.link)
                OR (a.link = '' AND d.link = '' AND d.title = a.title AND d.date = a.date)
            )
            AND (
                d.isUnread > a.isUnread
                OR (d.isUnread = a.isUnread AND d.isStarred > a.isStarred)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) > MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))))
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date > a.date)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date = a.date AND d.id > a.id)
            )
        ))
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN a.date END ASC,
            CASE WHEN :sortAscending = 0 THEN a.date END DESC
        """
    )
    fun queryArticleWithFeedByGroupIdWhenIsAll(
        accountId: Int, groupId: String, sortAscending: Boolean = false, hideDuplicates: Boolean = true
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @RewriteQueriesToDropUnusedColumns
    @Query(
        """
        SELECT a.id, a.date, a.title, a.author, a.rawDescription,
        a.shortDescription, a.fullContent, a.img, a.link, a.feedId,
        a.accountId, a.isUnread, a.isStarred, a.isReadLater, a.updateAt
        FROM article AS a
        LEFT JOIN feed AS b ON b.id = a.feedId
        LEFT JOIN `group` AS c ON c.id = b.groupId
        WHERE c.id = :groupId
        AND a.isStarred = :isStarred
        AND a.accountId = :accountId
        AND (:hideDuplicates = 0 OR NOT EXISTS (
            SELECT 1 FROM article AS d
            WHERE d.accountId = a.accountId
            AND d.id != a.id
            AND d.feedId IN (SELECT id FROM feed WHERE groupId = :groupId)
            AND d.isStarred = :isStarred
            AND (
                (a.link != '' AND d.link = a.link)
                OR (a.link = '' AND d.link = '' AND d.title = a.title AND d.date = a.date)
            )
            AND (
                d.isUnread > a.isUnread
                OR (d.isUnread = a.isUnread AND d.isStarred > a.isStarred)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) > MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))))
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date > a.date)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date = a.date AND d.id > a.id)
            )
        ))
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN a.date END ASC,
            CASE WHEN :sortAscending = 0 THEN a.date END DESC
        """
    )
    fun queryArticleWithFeedByGroupIdWhenIsStarred(
        accountId: Int, groupId: String, isStarred: Boolean, sortAscending: Boolean = false, hideDuplicates: Boolean = true
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @RewriteQueriesToDropUnusedColumns
    @Query(
        """
        SELECT a.id, a.date, a.title, a.author, a.rawDescription,
        a.shortDescription, a.fullContent, a.img, a.link, a.feedId,
        a.accountId, a.isUnread, a.isStarred, a.isReadLater, a.updateAt
        FROM article AS a
        LEFT JOIN feed AS b ON b.id = a.feedId
        LEFT JOIN `group` AS c ON c.id = b.groupId
        WHERE c.id = :groupId
        AND a.isUnread = :isUnread
        AND a.accountId = :accountId
        AND (:hideDuplicates = 0 OR NOT EXISTS (
            SELECT 1 FROM article AS d
            WHERE d.accountId = a.accountId
            AND d.id != a.id
            AND d.feedId IN (SELECT id FROM feed WHERE groupId = :groupId)
            AND d.isUnread = :isUnread
            AND (
                (a.link != '' AND d.link = a.link)
                OR (a.link = '' AND d.link = '' AND d.title = a.title AND d.date = a.date)
            )
            AND (
                d.isUnread > a.isUnread
                OR (d.isUnread = a.isUnread AND d.isStarred > a.isStarred)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) > MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))))
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date > a.date)
                OR (d.isUnread = a.isUnread AND d.isStarred = a.isStarred AND MAX(LENGTH(COALESCE(d.rawDescription, '')), LENGTH(COALESCE(d.fullContent, ''))) = MAX(LENGTH(COALESCE(a.rawDescription, '')), LENGTH(COALESCE(a.fullContent, ''))) AND d.date = a.date AND d.id > a.id)
            )
        ))
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN a.date END ASC,
            CASE WHEN :sortAscending = 0 THEN a.date END DESC
        """
    )
    fun queryArticleWithFeedByGroupIdWhenIsUnread(
        accountId: Int, groupId: String, isUnread: Boolean, sortAscending: Boolean = false, hideDuplicates: Boolean = true
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @Query(
        """
        SELECT * FROM article
        WHERE feedId = :feedId
        AND accountId = :accountId
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN date END ASC,
            CASE WHEN :sortAscending = 0 THEN date END DESC
        """
    )
    fun queryArticleWithFeedByFeedIdWhenIsAll(
        accountId: Int, feedId: String, sortAscending: Boolean = false
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @Query(
        """
        SELECT * from article
        WHERE feedId = :feedId
        AND isStarred = :isStarred
        AND accountId = :accountId
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN date END ASC,
            CASE WHEN :sortAscending = 0 THEN date END DESC
        """
    )
    fun queryArticleWithFeedByFeedIdWhenIsStarred(
        accountId: Int, feedId: String, isStarred: Boolean, sortAscending: Boolean = false
    ): PagingSource<Int, ArticleWithFeed>

    @Transaction
    @Query(
        """
        SELECT * FROM article
        WHERE feedId = :feedId
        AND isUnread = :isUnread
        AND accountId = :accountId
        ORDER BY
            CASE WHEN :sortAscending = 1 THEN date END ASC,
            CASE WHEN :sortAscending = 0 THEN date END DESC
        """
    )
    fun queryArticleWithFeedByFeedIdWhenIsUnread(
        accountId: Int, feedId: String, isUnread: Boolean, sortAscending: Boolean = false
    ): PagingSource<Int, ArticleWithFeed>
}
