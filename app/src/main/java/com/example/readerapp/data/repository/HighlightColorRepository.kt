package com.example.readerapp.data.repository

import com.example.readerapp.data.database.HighlightColorDao
import com.example.readerapp.data.model.HighlightColor
import kotlin.text.insert

class HighlightColorRepository(
    private val highlightColorDao: HighlightColorDao
) {
    fun observeHighlightColors() =
        highlightColorDao.observeAll()

    suspend fun getHighlightColor(id: Long) =
        highlightColorDao.getColorById(id)

    suspend fun addHighlightColor(color: HighlightColor): Long =
        highlightColorDao.insert(color)
}