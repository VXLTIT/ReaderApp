package com.example.readerapp.ui.storageinfo

import android.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.model.BookMemoryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class StorageInfoViewModel @Inject constructor(
    private val bookRepository: BookRepository,
) : ViewModel() {
    fun getColorForBook(id: Long): Int {
        val hue = (id * 40 % 360).toFloat()
        return Color.HSVToColor(floatArrayOf(hue, 0.6f, 0.9f))
    }

    val booksFlow = bookRepository.observeAllBooksWithSize()

    val memoryItems = booksFlow.map { books ->
        books.map {
            BookMemoryItem(
                bookId = it.bookId,
                title = it.title,
                sizeBytes = it.sizeBytes,
                color = getColorForBook(it.bookId)
            )
        }.sortedByDescending { it.sizeBytes }
    }

    fun List<BookMemoryItem>.totalSize(): Long {
        return sumOf {it.sizeBytes}
    }
}