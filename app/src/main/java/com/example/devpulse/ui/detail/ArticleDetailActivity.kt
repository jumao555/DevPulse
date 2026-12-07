package com.example.devpulse.ui.detail

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.devpulse.databinding.ActivityArticleDetailBinding

class ArticleDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArticleDetailBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityArticleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()

        //从跳转过来的Intent中取出标题和链接
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val url = intent.getStringExtra(EXTRA_URL).orEmpty()

        setupToolbar(title)
        setupWebView(url)
        setupBackPress()


    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupToolbar(title: String) {
        // 将MaterialToolbar 设为当前页面的 ActionBar,并开启左上角默认返回箭头
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = title

        //点击左上角返回箭头直接关闭详情页
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    // @SuppressLint("SetJavaScriptEnabled")：告知静态检查工具我们明确知晓开启JS的原因，消除黄色警告
    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView(url: String) {
        binding.webView.apply{
            settings.javaScriptEnabled = true //支持现代网页的JS渲染
            settings.domStorageEnabled = true // 支持网页本地存储，避免公众号/掘金白屏
            settings.loadWithOverviewMode = true // 缩放内容以适配手机屏幕
            settings.useWideViewPort = true // 支持网页viewport元标签

            //管家1：控制网页跳转行为，保证普通链接留在App内部打开
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    //判断协议头是否合法
                    val scheme = request?.url?.scheme.orEmpty()
                    return scheme != "http" && scheme != "https"
                }
            }

            //管家2 监听网页加载进度，驱动顶部的进度条显示与隐藏
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    binding.progressBar.progress = newProgress
                    //加载满100后自动隐藏进度条
                    binding.progressBar.isVisible = newProgress < 100
                }
            }
            if (url.isNotBlank()) {
                loadUrl(url)
            }
        }
    }

    // 使用现代 OnBackPressedDispatcher 拦截系统返回键，网页能后退就后退，否则关闭页面
    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object :
            OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack()
                } else {
                    // 先关闭当前拦截器，再把返回事件交还给系统默认行为(关闭Activity
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    // 标准 WebView 防内存泄露销毁流程
    override fun onDestroy() {
        binding.webView.apply {
            stopLoading()
            loadDataWithBaseURL(null, "", "text/html", "utf-8", null)
            clearHistory()
            // 先把WebView从父容器移除，再调用destroy
            (parent as? ViewGroup)?.removeView(this)
            webChromeClient = null
            destroy()
        }
        super.onDestroy()
    }

    // 伴生对象：封装安全的挑战入口，隐藏内部 Extra Key 杜绝调用方拼错Key
    companion object{
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_URL = "extra_url"

        fun start(context: Context, title: String, url: String) {
            val intent = Intent(context,
                ArticleDetailActivity::class.java).apply {
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_URL, url)
                }
            context.startActivity(intent)
        }
    }
}