package com.example.readerapp.data.model

enum class BookFormat(
    val extension: String,
    val mimeType: String,
    val description: String
) {
    TXT("txt", "text/plain", "Plain Text"),
    EPUB("epub", "application/epub+zip", "EPUB eBook"),
    PDF("pdf", "application/pdf", "PDF Document"),
    FB2("fb2.zip", "application/x-zip-compressed", "Fiction Book"),
    UNKNOWN("", "", "");

    companion object {
        val supportedExtensions: Set<String> = entries.map { it.extension.lowercase() }.toSet()

        fun getAllMimeTypes(): Array<String> = entries.map { it.mimeType }.toTypedArray()

        fun fromExtension(ext: String): BookFormat? {
            return entries.find { it.extension.equals(ext, ignoreCase = true) }
        }
    }
}