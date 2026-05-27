package com.example.readerapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.readerapp.R
import com.example.readerapp.data.model.ReadingTimeEntry

class ReadingTimeAdapter : ListAdapter<ReadingTimeEntry, ReadingTimeAdapter.ViewHolder>(ReadingTimeDiffCallback()) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val bookTitle: TextView = view.findViewById(R.id.book_title)
        val bookCover: ImageView = view.findViewById(R.id.book_cover)
        val readingTime: TextView = view.findViewById(R.id.reading_time)

        fun bind(entry: ReadingTimeEntry) {
            bookTitle.text = entry.bookTitle
            readingTime.text = formatTime(entry.totalTimeMilliseconds)

            bookCover.setImageResource(R.drawable.book_cover)

            Glide.with(itemView)
                .load("${itemView.context.filesDir}/images/${entry.coverPath}") // TODO you need to form path in the viewModel
                .placeholder(R.drawable.book_cover)
                .error(R.drawable.book_cover)
                .centerCrop()
                .into(bookCover)
        }

        private fun formatTime(milliseconds: Long): String {
            val context = itemView.context
            val hours = milliseconds / 1000 / 3600
            val minutes = (milliseconds / 1000 % 3600) / 60
            val seconds = milliseconds / 1000 % 60
            return if (hours > 0) {
                context.getString(R.string.num_h_num_mins)
            } else if (minutes > 0) {
                context.getString(R.string.num_mins_num_sec, minutes, seconds)
            } else {
                context.getString(R.string.num_sec, seconds)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reading_time, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class ReadingTimeDiffCallback : DiffUtil.ItemCallback<ReadingTimeEntry>() {
    override fun areItemsTheSame(old: ReadingTimeEntry, new: ReadingTimeEntry): Boolean {
        return old.bookId == new.bookId
    }

    override fun areContentsTheSame(old: ReadingTimeEntry, new: ReadingTimeEntry): Boolean {
        return old == new
    }
}