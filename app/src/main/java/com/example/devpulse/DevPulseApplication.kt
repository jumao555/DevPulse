package com.example.devpulse

import android.app.Application
import com.example.devpulse.data.local.AppDatabase

class DevPulseApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // 在进程启动时保存全局引用，方便全局安全初始化 Room 数据库
        instance = this
    }

    companion object {
        lateinit var instance: DevPulseApplication
        private set // 仅允许在类内部赋值，外部只读

        // 懒加载全局唯一数据库实例
        val database: AppDatabase by lazy {
            AppDatabase.getInstance(instance)
        }
    }
}