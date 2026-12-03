package com.example.devpulse.data.repository

import com.example.devpulse.data.model.Article
import com.example.devpulse.data.remote.RetrofitClient
import com.example.devpulse.data.remote.WanAndroidApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ArticleRepository (
    private val api : WanAndroidApi = RetrofitClient.api
){
    //suspend 挂起函数，返回值是kotlin标准库的
    suspend fun getHomeArticles(page: Int): Result<List<Article>> =
        // 切换到专门负责网络/磁盘读写的 IO 线程池，执行完自动切回原线程
        withContext(Dispatchers.IO) {
            try {
                val response = api.getHomeArticles(page)

                if (response.isSuccess && response.data != null) {
                    Result.success(response.data.datas)
                } else {
                    val msg = response.errorMsg.ifBlank {
                        "请求失败 (${response.errorCode})"
                    }
                    Result.failure(IllegalStateException(msg))
                }
            } catch (e: CancellationException) {
                //如果协程是被viewmodelScope取消的，必须原样重新抛出，不能当成普通网络错误吞掉

                //Kotlin 的结构化并发是靠抛出 CancellationException 来一层层通知父子协程停下来的。
                // 如果把它当普通异常吞掉变成了 Result.failure，外层协程会以为“没被取消，只是报错了”，
                // 导致已经退出页面的后台任务停不下来。
                throw e
            }
            catch (e: Exception) {
                // 捕获无网、超时、解析失败等异常，包装成 Result.failure 返回，防止 App 闪退
                Result.failure(e)
            }
        }

}