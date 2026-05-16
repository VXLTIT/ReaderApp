package com.example.readerapp.domain.model

data class OpdsLink(
    val href: String,
    val type: String?,
    val rel: String?,
    val title: String? = null
)
