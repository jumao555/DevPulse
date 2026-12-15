package com.example.devpulse.data.repository

import androidx.compose.ui.window.Dialog
import com.example.devpulse.DevPulseApplication
import com.example.devpulse.data.local.ArticleDao
import com.example.devpulse.data.local.toArticle
import com.example.devpulse.data.local.toEntity
import com.example.devpulse.data.model.Article
import com.example.devpulse.data.remote.RetrofitClient
import com.example.devpulse.data.remote.WanAndroidApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.xml.sax.ext.EntityResolver2


// 同时注入远程接口 api与本地数据库 articleDao
class ArticleRepository (
    private val api : WanAndroidApi = RetrofitClient.api,
    private val articleDao : ArticleDao = DevPulseApplication.database.articleDao()
){
    // 单一数据源（Flow 响应式数据流）
    // Room表一旦有更新，自动经过 .map 将 ArticleEntity转成Article推送给ViewModel
    val cacheArticle: Flow<List<Article>> =
        articleDao.observeArticles()
            .map { entities ->
                entities.map { entity -> entity.toArticle() }
            }

    // 2.刷新网络数据并写入本地数据库（之后Flow会自动推送
    suspend fun refreshHomeArticle(page: Int = 0): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getHomeArticles(page)
                if (response.isSuccess && response.data != null) {
                    val now = System.currentTimeMillis()

                    val entities = response.data.datas.mapIndexed { index, article ->
                        article.toEntity(sortOrder = index, cachedAt = now)
                    }

                    articleDao.replaceAll(entities)
                    Result.success(Unit)
                }else{
                    val msg = response.errorMsg.ifBlank { "请求失败(${response.errorCode})" }
                    Result.failure(IllegalStateException(msg))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    suspend fun hasCache(): Boolean = withContext(Dispatchers.IO) {
        articleDao.count() > 0
    }

}