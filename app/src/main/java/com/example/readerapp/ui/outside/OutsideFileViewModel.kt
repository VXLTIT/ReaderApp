package com.example.readerapp.ui.outside

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.readerapp.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OutsideFileViewModel @Inject constructor(
    private val bookRepository: BookRepository,
) : ViewModel() {

    suspend fun processFile(uri: Uri): Long? {
        return bookRepository.importBook(uri)
    }

}