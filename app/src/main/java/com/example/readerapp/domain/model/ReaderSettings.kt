package com.example.readerapp.domain.model

enum class TextAlignment { LEFT, CENTER, RIGHT, JUSTIFY }

data class ReaderSettings(
    val fontSize: Float = 16f,
    val fontFamily: String = "serif",
    val isPaged: Boolean = false,
    val lineSpacing: Float = 1.5f,
    val horizontalPadding: Int = 16,
    val alignment: TextAlignment = TextAlignment.LEFT
)
