package com.example.devpulse.data.model

data class Article(
    val id: Long = 0L,
    val title: String = "",
    val author: String = "",
    val shareUser: String = "",
    val superChapterName: String = "",
    val chapterName: String = "",
    val niceDate: String = "",
    val link: String = "",
    val collect: Boolean = false
) {
    // WanAndroid 有的文章 author 为空、用户名放在 shareUser 里，统一收口处理
    val displayAuthor: String
        get() = author.ifBlank { shareUser.ifBlank { "匿名" } }

    // 拼接分类标签，例如 "广场 / 广场Tab"
    val displayCategory: String
        get() = listOf(superChapterName, chapterName)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
}
