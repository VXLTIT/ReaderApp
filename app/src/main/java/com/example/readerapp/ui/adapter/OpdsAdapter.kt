package com.example.readerapp.ui.adapter

import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.domain.model.OpdsEntry

class OpdsAdapter(
    private val onBookClick: (OpdsEntry) -> Unit = {}
) : RecyclerView.Adapter<OpdsAdapter.OpdsViewHolder>() {

    private val books = mutableListOf<OpdsEntry>()

    fun submitList(books: List<OpdsEntry>) {
        this.books.clear()
        this.books.addAll(books)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OpdsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return OpdsViewHolder(view)
    }

    override fun onBindViewHolder(holder: OpdsViewHolder, position: Int) {
        val book = books[position]
        holder.bind(book)
        holder.itemView.setOnClickListener { onBookClick(book) }
    }

    override fun getItemCount() = books.size

    class OpdsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleView: TextView = itemView.findViewById(android.R.id.text1)
        private val subtitleView: TextView = itemView.findViewById(android.R.id.text2)

        fun bind(entry: OpdsEntry) {
            val isBook = entry.allDownloadLinks.isNotEmpty() || entry.downloadLink != null

            titleView.text = entry.title?.ifEmpty { "Без названия" }
            if (!isBook) {
                titleView.typeface = Typeface.DEFAULT_BOLD
            } else {
                titleView.typeface = Typeface.DEFAULT
            }

            if (isBook) {
                val formats = entry.allDownloadLinks
                    .mapNotNull { it.type?.substringAfterLast('/')?.replace("+zip", "")?.uppercase() }
                    .distinct()
                    .joinToString(", ")

                val authors = entry.authors.joinToString(", ").ifEmpty { "Автор не указан" }

                subtitleView.text = if (formats.isNotEmpty()) {
                    "$authors • [$formats]"
                } else {
                    authors
                }
                subtitleView.setTextColor(Color.BLACK)
            } else {
                val categoryInfo = if (entry.categories.isNotEmpty()) {
                    entry.categories.first()
                } else {
                    "Раздел каталога"
                }

                subtitleView.text = "📁 $categoryInfo"
                subtitleView.setTextColor(Color.GRAY)
            }
        }
    }
}