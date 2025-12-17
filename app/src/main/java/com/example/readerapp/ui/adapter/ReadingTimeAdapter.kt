package com.example.readerapp.ui.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.ReadingTimeEntry
import java.io.File

class ReadingTimeAdapter : ListAdapter<ReadingTimeEntry, ReadingTimeAdapter.ViewHolder>(ReadingTimeDiffCallback()) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val bookTitle: TextView = view.findViewById(R.id.book_title)
        val bookCover: ImageView = view.findViewById(R.id.book_cover)
        val readingTime: TextView = view.findViewById(R.id.reading_time)

        fun bind(entry: ReadingTimeEntry) {
            bookTitle.text = entry.bookTitle
            readingTime.text = formatTime(entry.totalTimeMilliseconds)

            bookCover.setImageResource(R.drawable.book)

            entry.coverPath?.let { coverPath ->
                val coverFile = File(itemView.context.filesDir, "images/$coverPath")
                if (coverFile.exists()) {
                    val bitmap = BitmapFactory.decodeFile(coverFile.absolutePath)
                    bookCover.setImageBitmap(bitmap)
                }
            }
        }

        private fun formatTime(milliseconds: Long): String {
            val hours = milliseconds / 1000 / 3600
            val minutes = (milliseconds / 1000 % 3600) / 60
            val seconds = milliseconds / 1000 % 60
            return if (hours > 0) {
                "${hours} ч. ${minutes} мин."
            } else if (minutes > 0) {
                "${minutes} мин. ${seconds} сек."
            } else {
                "${seconds} сек."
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