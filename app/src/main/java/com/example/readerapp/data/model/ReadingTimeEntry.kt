package com.example.readerapp.data.model

data class ReadingTimeEntry(
    val bookId: String,
    val bookTitle: String,
    val coverPath: String? = null,
    val totalTimeMilliseconds: Long
)