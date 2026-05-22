package com.example.readerapp.domain.manager

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.model.ParsedBookInfo
import com.example.readerapp.data.model.ParsedChapter
import com.example.readerapp.domain.model.PdfMetadata
import com.example.readerapp.domain.parser.EpubInfoParser
import com.example.readerapp.domain.parser.Fb2InfoParser
import com.example.readerapp.domain.parser.PdfInfoParser
import nl.siegmann.epublib.epub.EpubReader
import java.io.File
import java.io.FileInputStream
import kotlin.text.trim


// TODO fixes the functions parse...
// TODO fix all the ZIP!!!! ALL of it!!!
// If someone read it in github please dont scold me because my bad code. i'm not doing this on my own.

class BookManager(
    private val fileSystem: FileSystemManager,
    private val context: Context
) {

    fun getContext(): Context = context
    fun getFileSystemManager(): FileSystemManager = fileSystem

    fun importBookFromUri(uri: Uri): ParsedBookInfo? {
        val originalFileName = fileSystem.getFileNameFromUri(uri) ?: "unknown"

        val localFileName = fileSystem.copyBookFromUri(uri) ?: return null

        val bookFile = fileSystem.getBookFile(localFileName)
        val fileSize = bookFile.length()

        if (!bookFile.exists()) {
            return null
        }

        val format = detectFormat(uri, originalFileName)
        if (format == BookFormat.UNKNOWN) {
            Log.d("I'm bookManager", "Имя файла: $originalFileName")

            return null
        }
        Log.d("LOG", "i'm before when(bookManager)")
        return when (format) {
            BookFormat.EPUB -> parseEpubInfo(bookFile, localFileName, fileSize)
            BookFormat.FB2 -> parseFb2Info(bookFile, localFileName, fileSize)
            BookFormat.PDF -> parsePdfInfo(bookFile, originalFileName, fileSize)
            BookFormat.TXT -> parseTxtInfo(bookFile, originalFileName, fileSize)
            BookFormat.ZIP -> null
            BookFormat.UNKNOWN -> null
        }
    }


    private fun detectFormat(uri: Uri, filename: String): BookFormat {
        val extension = filename.substringAfterLast(".", "").lowercase()

        return when (extension) {
            "epub" -> BookFormat.EPUB
            "pdf" -> BookFormat.PDF
            "txt" -> BookFormat.TXT
            "fb2" -> BookFormat.FB2
            else -> {
                val mimeType = fileSystem.getMimeType(uri)
                when (mimeType) {
                    "application/epub+zip" -> BookFormat.EPUB
                    "application/pdf" -> BookFormat.PDF
                    "text/plain" -> BookFormat.TXT
                    "application/x-fictionbook+xml" -> BookFormat.FB2
                    else -> BookFormat.UNKNOWN
                }
            }
        }
    }

    private fun parseFb2Info(file: File, fileName: String, fileSize: Long): ParsedBookInfo {
        Log.d("LOG", "i'm in parseFb2Info")
        return try {
            val parser = Fb2InfoParser(file)
            val metadata = parser.parseMetadata()
            val coverInputStream = parser.extractCoverImage()
            val coverFile = fileSystem.saveCoverImage(coverInputStream!!)
            val fileHash = fileSystem.computeFileHash(file)

            val chapters = parser.parseChapters()

            if (metadata == null) {
                ParsedBookInfo(
                    title = file.nameWithoutExtension,
                    authors = emptyList(),
                    description = null,
                    language = null,
                    publisher = null,
                    publishDate = null,
                    identifier = null,
                    subject = null,
                    fileName = fileName,
                    format = BookFormat.FB2,
                    fileSize = fileSize,
                    coverImage = coverFile?.name,
                    fileHash = fileHash
                )
            } else {
                Log.d("FB2_META", "$metadata")
                ParsedBookInfo(
                    title = metadata.title ?: file.nameWithoutExtension,
                    authors = metadata.authors,
                    description = metadata.description,
                    language = metadata.language,
                    publisher = metadata.publisher,
                    publishDate = metadata.date,
                    identifier = metadata.identifier,
                    subject = metadata.subject,
                    fileName = fileName,
                    format = BookFormat.FB2,
                    fileSize = fileSize,
                    coverImage = coverFile?.name,
                    fileHash = fileHash,
                    chapters = chapters
                )
            }
        } catch (e: Exception) {
            val fileHash = fileSystem.computeFileHash(file)

            ParsedBookInfo(
                title = file.nameWithoutExtension,
                authors = emptyList(),
                description = null,
                language = null,
                publisher = null,
                publishDate = null,
                identifier = null,
                subject = null,
                fileName = fileName,
                format = BookFormat.FB2,
                fileSize = fileSize,
                coverImage = null,
                fileHash = fileHash
            )
        }
    }

    private fun parseEpubInfo(file: File, fileName: String, fileSize: Long): ParsedBookInfo {
        return try {
            val parser = EpubInfoParser(file)
            val metadata = parser.extractEpubMetadata()
            val coverInputStream = parser.extractCoverImage()
            val coverFile = fileSystem.saveCoverImage(coverInputStream!!)
            val fileHash = fileSystem.computeFileHash(file)

            val epubReader = EpubReader().readEpub(FileInputStream(file))
            val toc = epubReader.tableOfContents

            val tocMap = toc.tocReferences.associate { it.resource.id to it.title }

            val chapters = epubReader.spine.spineReferences.mapIndexed { i, ref ->
                val resId = ref.resource.id
                ParsedChapter(
                    title = tocMap[resId] ?: "Часть ${i + 1}",
                    href = resId,
                    index = i
                )
            }

            if (metadata == null) {
                Log.w("Epub book", "EPUB metadata is null for file: ${file.name}")
                ParsedBookInfo(
                    title = file.nameWithoutExtension,
                    authors = emptyList(),
                    description = null,
                    language = null,
                    publisher = null,
                    publishDate = null,
                    identifier = null,
                    subject = null,
                    fileName = fileName,
                    format = BookFormat.EPUB,
                    fileSize = fileSize,
                    coverImage = coverFile?.name,
                    fileHash = fileHash
                )
            } else {
                Log.d("EPUB_META", "$metadata")
                ParsedBookInfo(
                    title = metadata.title ?: file.nameWithoutExtension,
                    authors = metadata.authors,
                    description = metadata.description,
                    language = metadata.language,
                    publisher = metadata.publisher,
                    publishDate = metadata.date,
                    identifier = metadata.identifier,
                    subject = metadata.subject,
                    fileName = fileName,
                    format = BookFormat.EPUB,
                    fileSize = fileSize,
                    coverImage = coverFile?.name,
                    fileHash = fileHash,
                    chapters = chapters
                )
            }
        } catch (e: Exception) {
            val fileHash = fileSystem.computeFileHash(file)
            // Возвращаем минимальные данные даже при ошибке

            ParsedBookInfo(
                title = file.nameWithoutExtension,
                authors = emptyList(),
                description = null,
                language = null,
                publisher = null,
                publishDate = null,
                identifier = null,
                subject = null,
                fileName = fileName,
                format = BookFormat.EPUB,
                fileSize = fileSize,
                coverImage = null,
                fileHash = fileHash
            )
        }
    }

    private fun parsePdfInfo(file: File, fileName: String, fileSize: Long): ParsedBookInfo {
        val parser = PdfInfoParser(context, file)
        val metadata: PdfMetadata = parser.extractPdfMetadata()
        val coverBitmap = parser.extractCoverBitmap()

        var coverFile: File? = null
        if (coverBitmap != null) {
            coverFile = fileSystem.saveCoverBitmapImage(coverBitmap)
        }

        val fileHash = fileSystem.computeFileHash(file)

        return ParsedBookInfo(
            title = metadata.title ?: fileName,
            authors = metadata.author?.let { listOf(it) } ?: emptyList(),
            description = metadata.subject,
            language = null,
            publisher = metadata.producer ?: metadata.creator,
            publishDate = metadata.creationDate,
            identifier = null,
            subject = metadata.keywords, // TODO make it better
            fileName = file.name,
            format = BookFormat.PDF,
            fileSize = fileSize,
            coverImage = coverFile?.name,
            fileHash = fileHash
        )
    }

    private fun parseTxtInfo(file: File, originalFileName: String, fileSize: Long): ParsedBookInfo {
        val fileHash = fileSystem.computeFileHash(file)

        return ParsedBookInfo(
            title = originalFileName,
            authors = emptyList(),
            description = null,
            language = null,
            publisher = null,
            publishDate = null,
            identifier = null,
            subject = null,
            fileName = file.name,
            format = BookFormat.TXT,
            fileSize = fileSize,
            coverImage = null,
            fileHash = fileHash
        )
    }

    public fun deleteBookFileByPath(path: String) {
        fileSystem.deleteBook(path)
    }

    public fun deleteCoverByPath(path: String) {
        fileSystem.deleteCover(path)
    }

}