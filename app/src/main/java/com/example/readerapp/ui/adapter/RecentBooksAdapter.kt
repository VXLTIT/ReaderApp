package com.example.readerapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.readerapp.R
import com.example.readerapp.data.model.Book

class RecentBooksAdapter(
    private val onClick: (Book) -> Unit
): ListAdapter<Book, RecentBooksAdapter.ViewHolder>(DiffCallback()) {
    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.bookCover)
        val title: TextView = view.findViewById(R.id.bookTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_book, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val book = getItem(position)

        holder.title.text = book.title


        Glide.with(holder.itemView)
            .load("${holder.itemView.context.filesDir}/images/${book.coverPath}") // TODO you need to form path in the viewModel
            .placeholder(R.drawable.book_cover)
            .error(R.drawable.book_cover)
            .centerCrop()
            .into(holder.cover)

        holder.itemView.setOnClickListener {
            onClick(book)
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(old: Book, new: Book) =
            old.bookId == new.bookId

        override fun areContentsTheSame(old: Book, new: Book) =
            old == new
    }
}