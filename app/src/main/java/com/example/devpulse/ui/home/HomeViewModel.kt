package com.example.devpulse.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.devpulse.data.model.Article
import com.example.devpulse.data.repository.ArticleRepository
import com.example.devpulse.ui.common.UiState
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex

class HomeViewModel(
    private val repository: ArticleRepository = ArticleRepository()

)  : ViewModel(){

    //1.私有可变LiveData,只有ViewModel内部能修改它的值
    private val _articleState = MutableLiveData<UiState<List<Article>>>()

    //2.公开只读LiveData:Activity只能通过observe观察变化
    val articleState : LiveData<UiState<List<Article>>> =
        _articleState

    // 独立控制下拉刷新转圈动画，避免和展示本地缓存互相冲突
    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    // 一次性提示消息（用于 断网但本地有缓存 时弹Snackbar ,提示后需清空防止重复弹
    private val _offlineNotice = MutableLiveData<String?>()
    val offlineNotice: LiveData<String?> = _offlineNotice

    init {
        loadHomeArticles()
        observeCachedArticles()
    }


    // 启动协程持续收集Room数据库的Flow
    private fun observeCachedArticles() {
        viewModelScope.launch {
            repository.cacheArticle.collect { articles ->
                if (articles.isNotEmpty()) {
                    _articleState.value = UiState.Success(articles)
                }
            }
        }
    }
    // 向网络请求最新文章并同步到Room
    fun loadHomeArticles(page: Int = 0) {
        // viewModelScope.launch 默认在主线程（Main）启动一个协程，
        // 并且会自动跟随 ViewModel 的销毁而取消，防止内存泄漏
        viewModelScope.launch{
            val hasCache  = repository.hasCache()

            if (!hasCache) {
                _articleState.value = UiState.Loading
            }
            _isRefreshing.value = true

            try {
                val result = repository.refreshHomeArticle(page)
                result.onFailure { throwable ->
                    val errorMsg = throwable.localizedMessage ?: "网络开小差了，请稍后重试"
                    if (repository.hasCache()) {
                        _offlineNotice.value = "当前处于离线状态，已展示本地缓存"

                    } else {
                        _articleState.value = UiState.Error(errorMsg)
                    }
                }
            }finally {
                _isRefreshing.value = false
            }
        }

    }

    fun clearOfflineNotice() {
        _offlineNotice.value = null
    }
}