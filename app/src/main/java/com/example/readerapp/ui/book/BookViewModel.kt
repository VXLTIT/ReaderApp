package com.example.readerapp.ui.book

import androidx.lifecycle.ViewModel
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystemManager: FileSystemManager
) : ViewModel() {
    private var bookId: Long = 0L

    suspend fun getBook(bookId: Long): Book { // TODO replace with BookFullInfo
        val book = bookRepository.getBookById(bookId)

        return book!!
    }

    fun getCoverFullPath(coverPath: String): String {
        val coverFullPath = fileSystemManager.getFullImagePath(coverPath)
        return coverFullPath
    }




}