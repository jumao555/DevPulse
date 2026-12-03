package com.example.devpulse.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.devpulse.data.model.Article
import com.example.devpulse.databinding.ItemArticleBinding

class ArticleAdapter(
    // 高阶函数回调：把“点击某篇文章后做什么”交给外层页面决定，保持 Adapter 职责单一
    private val onArticleClick: (Article) -> Unit
) : ListAdapter<Article, ArticleAdapter.ArticleViewHolder>
    (DiffCallback) {
    // 1.创建卡片视图，只在屏幕需要新卡片时才会调用
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) :
    ArticleViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        //卡片的挂载由 RecyclerView 内部统一管理
        val binding = ItemArticleBinding.inflate(inflater, parent, false)
        return ArticleViewHolder(binding)


    }
    //绑定数据 把当前位置的数据填进卡片
    override fun onBindViewHolder(
        holder: ArticleViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    //inner内部类，允许直接访问外部类ArticleAdapter的onArticleClick回调
    inner class ArticleViewHolder(
        private val binding: ItemArticleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(article: Article) {
            binding.tvAuthor.text = article.displayAuthor
            binding.tvDate.text = article.niceDate
            binding.tvTitle.text = HtmlCompat.fromHtml(
                article.title,
                HtmlCompat.FROM_HTML_MODE_LEGACY
            )
            binding.tvCategory.text = article.displayCategory

            //给整张卡片设置点击监听，触发外部传入的回调函数
            binding.root.setOnClickListener {
                onArticleClick(article)
            }
        }
    }

    // companion object（伴生对象，类似 Java 的静态成员）
    companion object{
        private val DiffCallback = object :
        DiffUtil.ItemCallback<Article>() {
            override fun areItemsTheSame(oldItem: Article, newItem: Article): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Article, newItem: Article): Boolean {
                return oldItem == newItem
            }
        }
    }
}