package com.example.readerapp.ui.reader.epubReader

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.repository.AiRepository
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.SettingsRepository
import com.example.readerapp.domain.manager.FileSystemManager
import com.example.readerapp.domain.model.ReaderSettings
import com.example.readerapp.domain.model.TextAlignment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nl.siegmann.epublib.epub.EpubReader
import java.io.File
import java.io.FileInputStream
import java.nio.charset.Charset
import javax.inject.Inject

@HiltViewModel
class HtmlReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystem: FileSystemManager,
    private val aiRepository: AiRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _bookHtml = MutableStateFlow<String?>(null)
    val bookHtml: StateFlow<String?> = _bookHtml

    fun initLoad(bookId: Long) {
        if (_bookHtml.value == null) {
            loadBook(bookId)
        }
    }

    private fun loadBook(bookId: Long) {
        viewModelScope.launch {
            try {
                val format = getFormatByBookId(bookId)
                val file = getFileByBookId(bookId)

                val rawContent = when (format) {
                    BookFormat.EPUB -> loadEpubHtml(file)
                    BookFormat.TXT -> loadTxtHtml(file)
                    BookFormat.FB2 -> loadFb2Html(file)
                    else -> loadTxtHtml(file)
                }
                _bookHtml.value = wrapInHtmlTemplate(rawContent)
            } catch (e: Exception) {
                Log.e("ReaderViewModel", "Error loading book", e)
                _bookHtml.value = "<html><body>Error: ${e.message}</body></html>"
            }
        }
    }


    suspend fun getFileByBookId(bookId: Long): File {
        val filePath = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .filePath
        return fileSystem.getBookFile(filePath)
    }

    suspend fun loadEpubHtml(file: File): String {
        // TODO write great code (now you load the whole text in the book)

        FileInputStream(file).use { inputStream ->
            val book = EpubReader().readEpub(inputStream)

            val spine = book.spine
            if (spine.spineReferences.isEmpty()) return ""
            val rawHtml = buildString {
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

            val imageMap = getResourcesFromBook(book)
            val htmlWithImages = insertImageToHtml(imageMap, rawHtml)
            setRawHtml(htmlWithImages)
            // TODO make that you can change scroll-behavior
            return htmlWithImages
        }
    }

    private fun loadTxtHtml(file: File): String {
        return file.readText().replace("\n", "<br>")
    }

    private fun loadFb2Html(file: File): String {
        // TODO Implement fb2 reader
        return "hello, it's not implemented yet"
    }

    private fun wrapInHtmlTemplate(content: String): String {
        if (content.trim().startsWith("<html", ignoreCase = true)) return content

        return """
            <html>
            <head>
                <meta charset="utf-8">
                <style>
                    body {
                        transition: all 0.2s ease;
                        scroll-behavior: smooth;
                    }
                    img {
                        max-width: 100%;
                        height: auto;
                        break-inside: avoid;
                    }
                    p {
                        text-align: justify;
                    }
                </style>
            </head>
            <body>
                $content
            </body>
            </html>
        """.trimIndent()
    }

    val settings: StateFlow<ReaderSettings> = settingsRepository.readerSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReaderSettings()
        )

    fun updateFontSize(size: Float) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(fontSize = size) }
        }
    }

    fun updateFont(font: String) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(fontFamily = font) }
        }
    }

    fun updatePaged(paged: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(isPaged = paged) }
        }
    }

    fun updatePadding(padding: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(horizontalPadding = padding) }
        }
    }

    fun updateAlignment(alignment: TextAlignment) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(alignment = alignment) }
        }
    }

    fun resetToDefaultSettings() {
        viewModelScope.launch {
            settingsRepository.updateSettings { ReaderSettings() }
        }
    }

    fun getResourcesFromBook(book: nl.siegmann.epublib.domain.Book): Map<String?, String> {
        val resources = book.resources.all

        val imageMap = resources
            .filter { it.mediaType.name.startsWith("image") }
            .associate { res ->
                val base64 = android.util.Base64.encodeToString(res.data, android.util.Base64.NO_WRAP)
                val mime = res.mediaType.name
                val fileName = res.href

                fileName to "data:$mime;base64,$base64"
            }

        return imageMap
    }

    fun insertImageToHtml(imageMap: Map<String?, String>, html: String): String {
        val imgRegex = Regex("""(?:<img[^>]+src=|<image[^>]+xlink:href=)["']([^"']+)["']""", RegexOption.IGNORE_CASE)

        return imgRegex.replace(html) { matchResult ->
            val fullTag = matchResult.value
            val srcPath = matchResult.groups[1]?.value ?: return@replace fullTag

            val normalizedPath = srcPath.replace("../", "").replace("./", "")

            val base64Data = imageMap[srcPath]
                ?: imageMap[normalizedPath]
                ?: imageMap.entries.find { it.key?.endsWith(normalizedPath) == true }?.value

            if (base64Data != null) {
                fullTag.replace(srcPath, base64Data)
            } else {
                Log.w(
                    "EPUB_IMAGE",
                    "Could not find image for path: $srcPath (normalized: $normalizedPath)"
                )
                fullTag
            }
        }

    }

    private var plainTextCache: String = ""

    fun setRawHtml(html: String) {
        plainTextCache = android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_LEGACY).toString()
    }

    fun getTextForSummary(currentProgress: Float, pagesToBack: Int = 5): String {
        if (plainTextCache.isEmpty()) return ""

        val totalChars = plainTextCache.length
        val currentPos = (totalChars * currentProgress).toInt()

        val charsToExtract = pagesToBack * 600
        val startPos = (currentPos - charsToExtract).coerceAtLeast(0)

        return plainTextCache.substring(startPos, currentPos)
    }

    suspend fun getAiSummaryRecent(text: String): String? {
        val summary = aiRepository.summarize(text)
        return summary
    }

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage

    private val _totalPages = MutableStateFlow(1)
    val totalPages: StateFlow<Int> = _totalPages

    fun updatePageInfo(current: Int, total: Int) {
        _currentPage.value = current
        _totalPages.value = total
    }

    suspend fun getFormatByBookId(bookId: Long): BookFormat {
        val format = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .format

        return BookFormat.fromExtension(format)!!
    }


}