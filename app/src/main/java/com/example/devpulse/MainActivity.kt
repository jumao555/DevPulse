package com.example.devpulse

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.devpulse.databinding.ActivityMainBinding
import com.example.devpulse.ui.common.UiState
import com.example.devpulse.ui.detail.ArticleDetailActivity
import com.example.devpulse.ui.home.ArticleAdapter
import com.example.devpulse.ui.home.HomeViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // 通过 activity-ktx 委托获取 ViewModel：屏幕旋转重建 Activity 时会自动复用同一个实例
    private val viewModel : HomeViewModel by viewModels()

    // 列表适配器：用尾随 Lambda 传入点击某篇文章后的处理逻辑（Phase 2 再跳 WebView 详情页）
    private val articleAdapter = ArticleAdapter{ article ->
        val cleanTitle = HtmlCompat.fromHtml(
            article.title,
            HtmlCompat.FROM_HTML_MODE_LEGACY
        ).toString()
        ArticleDetailActivity.start(this,cleanTitle,article.link)
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        setupViews()
        observeUiState()

    }

    // 给根布局加上系统状态栏和底部导航栏的内边距，防止标题栏与手机状态栏重叠
    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root){ view,insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left,systemBars.top,systemBars.right,systemBars.bottom)
            insets
        }
    }

    private fun setupViews() {
        binding.rvArticles.layoutManager = LinearLayoutManager(this)
        binding.rvArticles.adapter = articleAdapter

        //下拉刷新时，通知ViewModel重新拉取第0页数据
        binding.swipRefresh.setOnRefreshListener {
            viewModel.loadHomeArticles(page = 0)
        }

        //出错页面点击“重新加载按钮，同样通知ViewModel重新拉取
        binding.btnRetry.setOnClickListener {
            viewModel.loadHomeArticles(page = 0)
        }
    }

    // 观察ViewModel暴露的只读LiveData，实现“数据状态驱动界面刷新
    private fun observeUiState() {
        viewModel.articleState.observe(this){ state ->
            when (state) {
                is UiState.Loading -> {
                    // 显示下拉转圈动画，同时隐藏错误占位层
                    binding.swipRefresh.isRefreshing = true
                    binding.layoutError.isVisible = false
                }

                is UiState.Success -> {
                    binding.swipRefresh.isRefreshing = false
                    binding.layoutError.isVisible = false
                    binding.rvArticles.isVisible = true
                    //显示列表并把最新文章交给ListAdapter去Diff计算并刷新RecyclerView
                    articleAdapter.submitList(state.data)
                }

                is UiState.Error -> {
                    binding.swipRefresh.isRefreshing = false
                    binding.rvArticles.isVisible = false
                    binding.layoutError.isVisible = true
                    binding.tvErrorMessage.text = state.message
                }
            }
        }
    }
}



