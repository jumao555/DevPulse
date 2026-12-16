package com.example.devpulse.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.devpulse.databinding.FragmentHomeBinding
import com.example.devpulse.ui.common.UiState
import com.example.devpulse.ui.detail.ArticleDetailActivity
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    private val articleAdapter = ArticleAdapter { article ->
        val cleanTitle = HtmlCompat.fromHtml(
            article.title,
            HtmlCompat.FROM_HTML_MODE_LEGACY
        ).toString()
        //fragment不是Context,通过requireContext()获取当前关联的上下文
        ArticleDetailActivity.start(requireContext(), cleanTitle, article.link)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }


    // 视图创建好后会回调这里，适合初始化控件和订阅LiveData
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViews()
        observeUiState()
    }

    private fun setupViews() {
        binding.rvArticles.layoutManager =
            LinearLayoutManager(requireContext())
        binding.rvArticles.adapter = articleAdapter

        binding.swipRefresh.setOnRefreshListener {
            viewModel.loadHomeArticles(page = 0)
        }
        binding.btnRetry.setOnClickListener {
            viewModel.loadHomeArticles(page = 0)
        }
    }

    private fun observeUiState() {
        // 必须传viewLifecycleOwner，确保Fragment视图销毁时自动解绑，避免内存泄漏
        viewModel.articleState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.swipRefresh.isRefreshing = true
                    binding.layoutError.isVisible = false
                }

                is UiState.Success -> {
                    binding.swipRefresh.isRefreshing = false
                    binding.layoutError.isVisible = false
                    binding.rvArticles.isVisible = true
                    articleAdapter.submitList(state.data)
                }

                is UiState.Error -> {
                    binding.swipRefresh.isRefreshing = false
                    binding.rvArticles.isVisible = false
                    binding.layoutError.isVisible = true
                    binding.tvErrorMessage.text  = state.message
                }
            }
        }

        //2.观察下拉刷新转圈状态
        viewModel.isRefreshing.observe(viewLifecycleOwner){refreshing ->
            binding.swipRefresh.isRefreshing = refreshing
        }

        //3.观察离线轻提示，弹出Snackbar 后立即通知ViewModel清空，防止切Tab回来重复弹
        viewModel.offlineNotice.observe(viewLifecycleOwner){message ->
            if (message != null) {
                Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                viewModel.clearOfflineNotice()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}