package com.example.readerapp.domain.model

sealed class ImportEvent {
    object Success : ImportEvent()
    object DuplicateError : ImportEvent()
    data class Error(val message: String) : ImportEvent()
}