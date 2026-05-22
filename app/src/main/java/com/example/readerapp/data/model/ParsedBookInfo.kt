package com.example.readerapp.data.model

data class ParsedBookInfo(
    val fileName: String,
    val title: String,
    val description: String?,
    val language: String?,
    val publisher: String?,
    val publishDate: String?,
    val identifier: String?,
    val subject: String?,
    val fileHash: String,
    val fileSize: Long,
    val authors: List<String>?,
    val format: BookFormat?,
    val coverImage: String?,
    val chapters: List<ParsedChapter> = emptyList()
)

data class ParsedChapter(
    val title: String,
    val href: String,
    val index: Int
)