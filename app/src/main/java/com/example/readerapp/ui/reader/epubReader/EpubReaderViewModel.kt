package com.example.readerapp.ui.reader.epubReader

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import nl.siegmann.epublib.epub.EpubReader
import java.io.File
import java.io.FileInputStream
import java.nio.charset.Charset
import javax.inject.Inject

@HiltViewModel
class EpubReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystem: FileSystemManager
) : ViewModel() {

    suspend fun getEpubHtmlByBookId(bookId: Long): String {

        // TODO write great code (now you can only get first chapter)

        val file = getFileByBookId(bookId)
        FileInputStream(file).use { inputStream ->
            val book = EpubReader().readEpub(inputStream)

            val spine = book.spine
            if (spine.spineReferences.isEmpty()) return ""

//            val firstSpineRef = spine.spineReferences[0]
//            val resource = firstSpineRef.resource
//
//            if (resource == null) return ""
//
//            val encoding = resource.inputEncoding ?: "utf-8"
//            val html = try {
//                String(resource.data, Charset.forName(encoding))
//            } catch (e: Exception) {
//                // Fallback на UTF-8, если кодировка не поддерживается
//                String(resource.data, Charsets.UTF_8)
//            }

            var rawHtml = buildString {
                for ((index, spineRef) in spine.spineReferences.withIndex()) {
                    val resource = spineRef.resource
                    if (resource == null) {
                        Log.e("EPUB", "Resource is null for spine index $index")
                        continue
                    }

                    if (resource.data == null) {
                        Log.e("EPUB", "Resource data is null for spine index $index")
                        continue
                    }

                    val encoding = resource.inputEncoding ?: "utf-8"
                    val content = try {
                        String(resource.data, Charset.forName(encoding))
                    } catch (e: Exception) {
                        Log.w("EPUB", "Failed to decode with $encoding, falling back to UTF-8", e)
                        try {
                            String(resource.data, Charsets.UTF_8)
                        } catch (e2: Exception) {
                            Log.e("EPUB", "Fallback to UTF-8 also failed", e2)
                            "<p>[ОШИБКА ЗАГРУЗКИ ГЛАВЫ $index]</p>"
                        }
                    }
                    append(content)

                }
            }

            Log.d("COUNT REFERENCES", "${spine.spineReferences.count()}")

            return """
            <html>
            <head>
                <meta charset="utf-8">
                <style>
                    body {
                        font-family: serif;
                        font-size: 18px;
                        line-height: 1.6;
                        padding: 16px;
                        text-align: justify;
                    }
                </style>
            </head>
            <body>
                $rawHtml
            </body>
            </html>
        """.trimIndent()
        }
    }


    suspend fun getFileByBookId(bookId: Long): File {
        val filePath = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .filePath
        return fileSystem.getBookFile(filePath)
    }
}