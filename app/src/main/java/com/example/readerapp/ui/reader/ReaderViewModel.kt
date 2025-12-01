package com.example.readerapp.ui.reader

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {

    val toggleToolbarEvent = MutableLiveData<Unit>()

    suspend fun getFormatByBookId(bookId: Long): BookFormat {
        val format = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .format

        return BookFormat.fromExtension(format)!!
    }
}