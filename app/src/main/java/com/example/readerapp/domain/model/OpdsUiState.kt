package com.example.readerapp.domain.model

import com.example.readerapp.data.model.ParsedBookInfo

sealed interface OpdsUiState {
    object Loading : OpdsUiState
    data class Success(val feed: OpdsFeed) : OpdsUiState
    data class Error(val message: String) : OpdsUiState

    data class BookImported(val bookId: Long) : OpdsUiState

}