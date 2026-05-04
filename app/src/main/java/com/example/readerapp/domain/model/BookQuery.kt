package com.example.readerapp.domain.model

data class BookQuery(
    val search: String = "",
    val filter: BookFilter = BookFilter.ALL,
    val sort: BookSort = BookSort.DATE_DESC,
    val collectionId: Long? = null,
    val selectedTags: Set<Long> = emptySet()
)
