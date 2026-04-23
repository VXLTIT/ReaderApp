package com.example.readerapp.domain.model

data class ReaderSettings(
    val fontSize: Float = 16f,
    val fontFamily: String = "serif",
    val isPaged: Boolean = true,
    val lineSpacing: Float = 1.5f,
    val horizontalPadding: Int = 16
)
