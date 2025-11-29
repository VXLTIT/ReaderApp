package com.example.readerapp.domain.manager

import android.content.Context
import android.net.Uri
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.model.ParsedBookInfo

class BookManager(
    private val fileSystem: FileSystemManager,
    private val context: Context
) {

    fun importBookFromUri(uri: Uri): ParsedBookInfo? {
        val title = fileSystem.getFileNameFromUri(uri)
        val filename = fileSystem.copyBookFromUri(uri) ?: return null
        val fileSize = fileSystem.getFileSizeFromUri(uri) ?: return null
        val format = detectFormat(uri, filename)

        // TODO replace with epub parser, pdf parser, txt parser

        return ParsedBookInfo(
            fileName = filename,
            title = title,
            fileSize = fileSize,
            authors = listOf("неизвестно"),
            format = format,
            coverImage = null
        )
    }


    private fun detectFormat(uri: Uri, filename: String): BookFormat {
        val mimeType = fileSystem.getMimeType(uri)
        val extension = filename.substringAfterLast(".").lowercase()

        return when {
            mimeType == "application/epub+zip" || extension == "epub" -> BookFormat.EPUB
            mimeType == "application/pdf" || extension == "pdf" -> BookFormat.PDF
            mimeType == "text/plain" || extension == "txt" -> BookFormat.TXT
            else -> BookFormat.UNKNOWN
        }
    }


}