package com.example.readerapp.ui.opds

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.repository.BookDownloadRepository
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.OpdsRepository
import com.example.readerapp.domain.model.OpdsEntry
import com.example.readerapp.domain.model.OpdsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpdsViewModel @Inject constructor(
    private val opdsRepository: OpdsRepository,
    private val bookDownloadRepository: BookDownloadRepository,
    private val bookRepository: BookRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<OpdsUiState>(
        OpdsUiState.Loading
    )
    val uiState = _uiState.asStateFlow()

    fun loadCatalog(url: String) {
        viewModelScope.launch {
            _uiState.value = OpdsUiState.Loading

            val result = opdsRepository.loadFeed(url)
            _uiState.value = when {
                result.isSuccess -> OpdsUiState.Success(result.getOrNull()!!)
                result.isFailure -> OpdsUiState.Error(result.exceptionOrNull().toUserMessage())
                else -> {
                    OpdsUiState.Error("Неизвестная ошибка")
                }
            }
        }
    }

    fun downloadAndImportBook(entry: OpdsEntry, baseUrl: String) {

        val relativeUrl = entry.downloadLink ?: return

        viewModelScope.launch {
            _uiState.value = OpdsUiState.Loading

            try {
                val absoluteUrl = if (relativeUrl.startsWith("http")) {
                    relativeUrl
                } else {
                    val baseUri = java.net.URI(baseUrl)
                    baseUri.resolve(relativeUrl).toString()
                }

                Log.d("DownloadDebug", "Full URL: $absoluteUrl")

                val uriResult = bookDownloadRepository.downloadBookToUri(absoluteUrl, entry.title)
                uriResult.onSuccess { uri ->
                    val parsedBookId = bookRepository.importBook(uri)
                    if (parsedBookId != null) {
                        _uiState.value = OpdsUiState.BookImported(parsedBookId)
                    } else {
                        _uiState.value = OpdsUiState.Error("Не удалось обработать книгу")
                    }
                }.onFailure { error ->
                    _uiState.value = OpdsUiState.Error("Ошибка скачивания: ${error.message}")
                }
            } catch (e: Exception) {
                _uiState.value = OpdsUiState.Error("Ошибка формирования ссылки: ${e.message}")
            }
        }

//        entry.downloadLink?.let { relativeUrl ->
//            val absoluteUrl = if (relativeUrl.startsWith("http")) {
//                relativeUrl
//            } else {
//                val cleanBase = baseUrl.trimEnd('/')
//                val cleanPath = if (relativeUrl.startsWith('/')) relativeUrl else "/$relativeUrl"
//                "$cleanBase$cleanPath"
//            }
//            Log.d("Download path: ", absoluteUrl)
//
//            viewModelScope.launch {
//                _uiState.value = OpdsUiState.Loading
//
//                val uriResult = bookDownloadRepository.downloadBookToUri(absoluteUrl, entry.title)
//                uriResult.onSuccess { uri ->
//                    val parsedBookId = bookRepository.importBook(uri)
//                    if (parsedBookId != null) {
//                        _uiState.value = OpdsUiState.BookImported(parsedBookId)
//                    } else {
//                        _uiState.value = OpdsUiState.Error("Не удалось обработать книгу")
//                    }
//                }.onFailure { error ->
//                    _uiState.value = OpdsUiState.Error("Ошибка скачивания: ${error.message}")
//                }
//            }
//        }
    }


}

private fun Throwable?.toUserMessage(): String {
    this?.printStackTrace()
    return when (this) {
        is java.net.UnknownHostException -> "Хост не найден (проверьте URL и интернет)"
        is java.net.SocketTimeoutException -> "Таймаут соединения"
        is java.io.IOException -> "Ошибка сети: ${this.message}"
        is org.xmlpull.v1.XmlPullParserException -> "Ошибка парсинга XML: ${this.message}"
        else -> "Ошибка: ${this?.message ?: "неизвестная"}"
    }
}