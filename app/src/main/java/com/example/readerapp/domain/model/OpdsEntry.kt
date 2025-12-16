package com.example.readerapp.domain.model

data class OpdsEntry(
    val id: String? = null,
    val title: String? = null,
    val authors: List<String> = emptyList<String>(),
    val summary: String? = null,
    val downloadLink: String? = null,    // ← книга
    val navigationLink: String? = null,  // ← подкаталог
    val categories: List<String> = emptyList(),
)