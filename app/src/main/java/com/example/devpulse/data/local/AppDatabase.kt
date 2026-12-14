package com.example.devpulse.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// entities 列出当前数据库包含的所有表；version 是数据库版本号（以后改表结构时需要递增）；
// exportSchema = false 暂时关闭导出 JSON 表结构文件，消除编译警告
@Database(
    entities = [ArticleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // 抽象方法：Room 编译期会自动实现它，返回 ArticleDao 实例
    abstract fun articleDao(): ArticleDao

    companion object {
        // @Volatile：确保多线程环境下 INSTANCE 的修改对所有线程立即可见（双重检查锁标准写法）
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // 双重检查锁（DCL）单例模式：《Android 进阶之光》第 6 章高频面试题！
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    // 务必使用 applicationContext，避免持有 Activity 导致内存泄漏
                    context.applicationContext,
                    AppDatabase::class.java,
                    "devpulse.db" // 存在手机私有目录下的 SQLite 数据库文件名
                ).build().also { INSTANCE = it }
            }
        }
    }
}