package com.example.readerapp.domain.model

import com.example.readerapp.data.model.Book

data class UiBookItem(
    val book: Book,
    val authors: String
)
