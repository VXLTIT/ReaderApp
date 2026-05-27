package com.example.readerapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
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
            .inflate(R.layout.item_opds_entry, parent, false)
        return OpdsViewHolder(view)
    }

    override fun onBindViewHolder(holder: OpdsViewHolder, position: Int) {
        val book = books[position]
        holder.bind(book)
        holder.itemView.setOnClickListener { onBookClick(book) }
    }

    override fun getItemCount() = books.size

    class OpdsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleView: TextView = itemView.findViewById(R.id.textTitle)
        private val subtitleView: TextView = itemView.findViewById(R.id.textSubtitle)
        private val iconView: ImageView = itemView.findViewById(R.id.entryIcon)
        private val arrowView: ImageView = itemView.findViewById(R.id.arrowIcon)
        private val context = itemView.context

        fun bind(entry: OpdsEntry) {
            val isBook = entry.allDownloadLinks.isNotEmpty() || entry.downloadLink != null
            titleView.text = entry.title?.ifEmpty { context.getString(R.string.no_name) }

            if (isBook) {
                iconView.setImageResource(R.drawable.book_cover)
                arrowView.setImageResource(R.drawable.ic_storage)
                arrowView.rotation = 0f

                val formats = entry.allDownloadLinks
                    .mapNotNull { it.type?.substringAfterLast('/')?.replace("+zip", "")?.uppercase() }
                    .distinct()
                    .joinToString(", ")
                val authors = entry.authors.joinToString(", ").ifEmpty { context.getString(R.string.author_not_specified) }

                subtitleView.text = if (formats.isNotEmpty()) "$authors • $formats" else authors
            } else {
                // Стиль для папки/раздела
                iconView.setImageResource(R.drawable.ic_library_books)
                arrowView.setImageResource(R.drawable.ic_arrow_back)
                arrowView.rotation = 180f

                val categoryInfo = entry.categories.firstOrNull() ?: context.getString(R.string.catalog_section)
                subtitleView.text = context.getString(R.string.folder_name, categoryInfo)
            }

            //itemView.setOnClickListener { onBookClick(entry) }
        }
    }
}