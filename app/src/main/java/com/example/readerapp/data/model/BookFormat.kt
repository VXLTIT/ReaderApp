package com.example.readerapp.data.model

enum class BookFormat(
    val extension: String,
    val mimeType: String,
    val description: String
) {
    TXT("txt", "text/plain", "Plain Text"),
    EPUB("epub", "application/epub+zip", "EPUB eBook"),
    PDF("pdf", "application/pdf", "PDF Document"),
    FB2("fb2", "application/octet-stream", "Fiction Book"),

    ZIP("zip", "application/zip", "ZIP Archive"),

    UNKNOWN("", "", "");

    companion object {
        val supportedExtensions: Set<String> = entries.map { it.extension.lowercase() }.toSet()

        fun getAllMimeTypes(): Array<String> = entries
            .map { it.mimeType }
            .filter { it.isNotEmpty() }
            .toTypedArray()

        fun fromExtension(ext: String): BookFormat? {
            return entries.find { it.extension.equals(ext, ignoreCase = true) }
        }
    }
}