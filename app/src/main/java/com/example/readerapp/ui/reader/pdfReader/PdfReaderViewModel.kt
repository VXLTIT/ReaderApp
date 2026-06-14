package com.example.readerapp.ui.reader.pdfReader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.SettingsRepository
import com.example.readerapp.domain.manager.FileSystemManager
import com.example.readerapp.domain.model.ReaderSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class PdfReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystem: FileSystemManager,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    suspend fun getFileByBookId(bookId: Long): File {
        val filePath = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .filePath
        return fileSystem.getBookFile(filePath)
    }

    val settings: StateFlow<ReaderSettings> = settingsRepository.readerSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReaderSettings()
        )

    fun updatePaged(paged: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(isPaged = paged) }
        }
    }
}