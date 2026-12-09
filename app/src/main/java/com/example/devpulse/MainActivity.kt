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
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.devpulse.databinding.ActivityMainBinding
import com.example.devpulse.ui.common.UiState
import com.example.devpulse.ui.detail.ArticleDetailActivity
import com.example.devpulse.ui.home.ArticleAdapter
import com.example.devpulse.ui.home.HomeViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        setupNavigation()

    }

    // 给根布局加上系统状态栏和底部导航栏的内边距，防止标题栏与手机状态栏重叠
    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }

    private fun setupNavigation() {
        // 使用fragmentContainerView时，必须通过supportFragmentManager来获取NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        //声明这四个都是顶级页面，切换tab时顶部toolbar不会错误显示返回箭头
        val appBarConfig = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.topicsFragment,
                R.id.bookmarksFragment,
                R.id.profileFragment
            )
        )

        //顶部标题栏联动，切换tab时自动更新Toolbar文字
        binding.toolbar.setupWithNavController(navController, appBarConfig)
        // 底部导航栏联动，点击图标自动切换到导航图里相同ID的Fragment
        binding.bottomNav.setupWithNavController(navController)
    }
}






