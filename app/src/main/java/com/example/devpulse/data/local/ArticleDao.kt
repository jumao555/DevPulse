package com.example.devpulse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

// @Dao 标记这是数据访问接口，Room 会在编译期自动生成真正的 SQLite 操作实现类
@Dao
interface ArticleDao {

    // 返回 Flow<List<ArticleEntity>>（响应式查询，不需要加 suspend！）：
    // 只要 articles 表里有任何增删改，Room 会自动把最新排序后的列表推送给收集者！
    @Query("SELECT * FROM articles ORDER BY sortOrder ASC")
    fun observeArticles(): Flow<List<ArticleEntity>>

    // 一次性查询当前缓存条数（判断是否已有本地缓存）
    @Query("SELECT COUNT(*) FROM articles")
    suspend fun count(): Int

    // 批量插入：OnConflictStrategy.REPLACE 表示如果主键 id 已存在，直接用最新数据覆盖旧记录
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<ArticleEntity>)

    // 清空表内所有缓存文章
    @Query("DELETE FROM articles")
    suspend fun clearAll()

    // 预留给 Step 2.5 WorkManager：删除早于指定时间戳的过期文章
    @Query("DELETE FROM articles WHERE cachedAt < :expireBefore")
    suspend fun deleteExpired(expireBefore: Long)

    // @Transaction（数据库事务）：保证“先清空旧缓存 + 再插入新缓存”要么全部成功，要么全部回滚！
    // 这样界面观察 Flow 时不会出现“清空瞬间列表突然闪白一下”的抖动现象！
    @Transaction
    suspend fun replaceAll(articles: List<ArticleEntity>) {
        clearAll()
        insertAll(articles)
    }
}