package com.example.readerapp

import android.content.Context
import android.content.Intent
import com.example.readerapp.ui.reader.ReaderActivity

class BookUtils {
    companion object {
        fun openBookInReader(context: Context, bookId: Long) {
            val intent = Intent(context, ReaderActivity::class.java)
            intent.putExtra("bookId", bookId)
            context.startActivity(intent)
        }

        fun openBookInReader(context: Context, bookId: Long, fromOutside: Boolean) {
            val intent = Intent(context, ReaderActivity::class.java)
            intent.putExtra("bookId", bookId)
            context.startActivity(intent)
        }
    }
}