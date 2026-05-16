package com.example.readerapp.domain.model

data class OpdsEntry(
    val id: String? = null,
    val title: String? = null,
    val authors: List<String> = emptyList(),
    val summary: String? = null,
    val downloadLink: String? = null,
    val allDownloadLinks: List<OpdsLink> = emptyList(),
    val navigationLink: String? = null,
    val relatedLinks: List<OpdsLink> = emptyList(),
    val categories: List<String> = emptyList(),
)