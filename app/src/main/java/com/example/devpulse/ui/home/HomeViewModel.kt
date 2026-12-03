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

    init {
        loadHomeArticles()
    }

    //加载首页文章
    fun loadHomeArticles(page: Int = 0) {
        // viewModelScope.launch 默认在主线程（Main）启动一个协程，
        // 并且会自动跟随 ViewModel 的销毁而取消，防止内存泄漏
        viewModelScope.launch{
            //1.拿到加载中的状态，当前在主线程
            _articleState.value = UiState.Loading

            //2.调用仓库层挂起函数，协程在这里会挂起IO线程拿完数据，期间 主线程完全自由
            val result = repository.getHomeArticles(page)

            //3.网络数据回来后自动恢复到主线程，根据成功/失败更新状态，通知Ui刷新
            result.onSuccess { articles ->
                _articleState.value = UiState.Success(articles)
            }
            result.onFailure { throwable ->
                _articleState.value = UiState.Error(
                    throwable.localizedMessage ?:"网络开小差了，请稍后重试"
                )
            }
        }

    }
}