package com.example.readerapp.data.model

data class ParsedBookInfo(
    val fileName: String,
    val title: String,
    val fileSize: Long,
    val authors: List<String>?,
    val format: BookFormat?,
    val coverImage: String?
)