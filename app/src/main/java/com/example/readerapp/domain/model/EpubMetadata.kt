package com.example.readerapp.domain.model

data class EpubMetadata(
    val title: String?,
    val authors: List<String>,
    val description: String?,
    val language: String?,
    val publisher: String?,
    val date: String?,
    val identifier: String?,
    val subject: String?,
    val rights: String?
)
