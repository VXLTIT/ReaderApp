package com.example.readerapp.ui.opds

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.R
import com.example.readerapp.data.repository.BookDownloadRepository
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.OpdsRepository
import com.example.readerapp.domain.model.OpdsEntry
import com.example.readerapp.domain.model.OpdsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpdsViewModel @Inject constructor(
    private val opdsRepository: OpdsRepository,
    private val bookDownloadRepository: BookDownloadRepository,
    private val bookRepository: BookRepository,
    @ApplicationContext private val context: Context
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
                result.isFailure -> OpdsUiState.Error(result.exceptionOrNull().toUserMessage(context))
                else -> {
                    OpdsUiState.Error(context.getString(R.string.unknown_error))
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
                        _uiState.value = OpdsUiState.Error(context.getString(R.string.cant_process_book))
                    }
                }.onFailure { error ->
                    _uiState.value = OpdsUiState.Error(context.getString(R.string.downloading_error))
                }
            } catch (e: Exception) {
                _uiState.value = OpdsUiState.Error(context.getString(R.string.Forming_link_error))
            }
        }
    }


}

private fun Throwable?.toUserMessage(context: Context): String {
    this?.printStackTrace()
    return when (this) {
        is java.net.UnknownHostException -> context.getString(R.string.host_not_found)
        is java.net.SocketTimeoutException -> context.getString(R.string.Connection_timeout)
        is java.io.IOException -> context.getString(R.string.network_error)
        is org.xmlpull.v1.XmlPullParserException -> context.getString(R.string.parse_xml_error)
        else -> context.getString(R.string.unknown_error)
    }
}