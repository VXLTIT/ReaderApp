package com.example.readerapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.domain.model.BookMemoryItem

class BooksStorageAdapter : RecyclerView.Adapter<BooksStorageAdapter.ViewHolder>() {

    private val items = mutableListOf<BookMemoryItem>()

    fun submitList(newItems: List<BookMemoryItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val colorView: View = view.findViewById(R.id.colorView)
        val title: TextView = view.findViewById(R.id.title)
        val size: TextView = view.findViewById(R.id.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book_memory, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.title.text = item.title
        holder.size.text = formatSize(item.sizeBytes)
        holder.colorView.setBackgroundColor(item.color)
    }

    override fun getItemCount() = items.size

    private fun formatSize(bytes: Long): String {
        val kb = bytes / 1024
        val mb = kb / 1024
        return if (mb > 0) "${mb} MB" else "${kb} KB"
    }
}