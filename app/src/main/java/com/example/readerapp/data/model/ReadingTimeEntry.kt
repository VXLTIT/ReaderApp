package com.example.readerapp.data.model

data class ReadingTimeEntry(
    val bookId: Int,
    val bookTitle: String,
    val coverPath: String? = null,
    val totalTimeMilliseconds: Long
)