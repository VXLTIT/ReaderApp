package com.example.readerapp.ui.reader.pdfReader

import androidx.lifecycle.ViewModel
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import java.io.File
import javax.inject.Inject

@HiltViewModel
class PdfReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystem: FileSystemManager
) : ViewModel() {

    suspend fun getFileByBookId(bookId: Long): File {
        val filePath = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .filePath
        return fileSystem.getBookFile(filePath)
    }
}