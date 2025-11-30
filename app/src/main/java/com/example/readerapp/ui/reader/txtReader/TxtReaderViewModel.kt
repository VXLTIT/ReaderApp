package com.example.readerapp.ui.reader.txtReader

import androidx.lifecycle.ViewModel
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class TxtReaderViewModel  @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystem: FileSystemManager
) : ViewModel() {

    suspend fun getTextByBookId(bookId: Long): String? {
        // TODO replace with great code
        val filePath = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .filePath
        val bookFile = fileSystem.getBookFile(filePath)

        return bookFile.readText()
    }
}