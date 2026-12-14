package com.example.devpulse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.devpulse.data.model.Article

@Entity(tableName = "articles")
data class ArticleEntity(
    // @PrimaryKey 标签用于指定该字段作为表的主键
    @PrimaryKey
    val id: Long,
    val title: String,
    val author: String,
    val shareUser: String,
    val superChapterName: String,
    val chapterName: String,
    val niceDate: String,
    val link: String,
    val collect: Boolean,
    // 额外字段1：记录文章在接口返回列表中的先后顺序（否则按主键Id查出来会打乱首页排序
    val sortOrder: Int,
    // 额外字段2:记录写入缓存时的毫秒时间戳，方便Step 2.5用WorkManager清理过期缓存
    val cachedAt: Long = System.currentTimeMillis()
)

// Kotlin 扩展函数：
// 1. 数据库实体 -> 业务/UI 使用的 Article 模型
fun ArticleEntity.toArticle() : Article = Article(
    id = id,
    title = title,
    author = author,
    shareUser = shareUser,
    superChapterName = superChapterName,
    chapterName = chapterName,
    niceDate = niceDate,
    link = link,
    collect = collect
)

// 2. 网络拿回来的 Article 模型 -> 存入数据库的 ArticleEntity
fun Article.toEntity(sortOrder: Int, cachedAt: Long =
    System.currentTimeMillis()): ArticleEntity =
    ArticleEntity(
        id = id,
        title = title,
        author = author,
        shareUser = shareUser,
        superChapterName = superChapterName,
        chapterName = chapterName,
        niceDate = niceDate,
        link = link,
        collect = collect,
        sortOrder = sortOrder,
        cachedAt = cachedAt
    )
