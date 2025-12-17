package com.example.readerapp.ui.adapter

import android.graphics.Color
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
        private val authorView: TextView = itemView.findViewById(android.R.id.text2)

        fun bind(entry: OpdsEntry) {
            val title = if (entry.downloadLink != null) {
                if (entry.downloadLink.contains("noimages")) {
                    entry.title?.ifEmpty { "Без названия" } + " (Книга без изображений)"
                } else {
                    entry.title?.ifEmpty { "Без названия" } + " (Книга с изображениями)"
                }
            } else {
                entry.title?.ifEmpty { "Без названия" }
            }

            titleView.text = title?.ifEmpty { "Без названия" }

            if (entry.navigationLink != null) {
                authorView.text = "Каталог"
                authorView.setTextColor(Color.GRAY)
            } else {
                authorView.text = entry.authors.joinToString(", ") { it.ifEmpty { "Автор не указан" } }
                authorView.setTextColor(Color.BLACK)
            }
        }
    }
}