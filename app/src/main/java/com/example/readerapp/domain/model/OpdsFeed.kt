package com.example.readerapp.domain.model

data class OpdsFeed(
    val title: String,
    val entries: List<OpdsEntry>,
    val nextLink: String? = null,
    val prevLink: String? = null,
    val selfLink: String? = null,
    val icon: String? = null
)
