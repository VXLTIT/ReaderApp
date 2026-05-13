package com.example.readerapp.data.model

enum class PositionType {
    PERCENTAGE,        // процент
    ABSOLUTE,          // абсолютная позиция в тексте
    CHAPTER_OFFSET,    // позиция внутри главы
    WEBVIEW_SCROLL_Y,  // позиция скролла
    EPUB_CFI,           // EPUB CFI позиция
    PARAGRAPH_ID
}