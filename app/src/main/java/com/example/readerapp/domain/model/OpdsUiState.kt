package com.example.readerapp.domain.model

sealed interface OpdsUiState {
    object Loading : OpdsUiState
    data class Success(val feed: OpdsFeed) : OpdsUiState
    data class Error(val message: String) : OpdsUiState
}