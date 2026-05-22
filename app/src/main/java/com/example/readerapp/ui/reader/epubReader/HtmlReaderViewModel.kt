package com.example.readerapp.ui.reader.epubReader

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.model.Chapter
import com.example.readerapp.data.model.PositionType
import com.example.readerapp.data.model.ReadingProgress
import com.example.readerapp.data.repository.AiRepository
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.ReadingRepository
import com.example.readerapp.data.repository.SettingsRepository
import com.example.readerapp.domain.manager.FileSystemManager
import com.example.readerapp.domain.model.ReaderSettings
import com.example.readerapp.domain.model.TextAlignment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nl.siegmann.epublib.epub.EpubReader
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.File
import java.io.FileInputStream
import java.nio.charset.Charset
import javax.inject.Inject
import javax.xml.parsers.DocumentBuilderFactory

@HiltViewModel
class HtmlReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystem: FileSystemManager,
    private val aiRepository: AiRepository,
    private val settingsRepository: SettingsRepository,
    private val readingRepository: ReadingRepository
) : ViewModel() {

    private val _bookHtml = MutableStateFlow<String?>(null)
    val bookHtml: StateFlow<String?> = _bookHtml

    fun initLoad(bookId: Long) {
        if (_bookHtml.value != null) return

        viewModelScope.launch {
            loadBook(bookId)
            loadTableOfContents(bookId)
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
                _savedParagraphIndex.value = readingRepository.getProgressForBook(bookId)?.position?.toInt() ?: 0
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

        val dbChapters = _toc.value.toMutableList()
        var currentParagraphIndex = 0
        val mappedChapters = mutableListOf<Chapter>()

        val tagRegex = Regex("<(p|h[1-6])(>|\\s+[^>]*>)")

        FileInputStream(file).use { inputStream ->
            val book = EpubReader().readEpub(inputStream)
            val spine = book.spine
            val rawHtml = buildString {
                for (spineRef in spine.spineReferences) {
                    val res = spineRef.resource ?: continue

                    dbChapters.filter { it.filePath == res.id }.forEach { chapter ->
                        mappedChapters.add(chapter.copy(chapterIndex = currentParagraphIndex))
                    }

                    val encoding = res.inputEncoding ?: "utf-8"
                    val content = String(res.data, Charset.forName(encoding))

                    val bodyContent = Regex("<body[^>]*>([\\s\\S]*?)</body>", RegexOption.IGNORE_CASE)
                        .find(content)?.groups?.get(1)?.value ?: content

                    append(bodyContent)

                    val countInThisResource = tagRegex.findAll(bodyContent).count()
                    currentParagraphIndex += countInThisResource

                }
            }

            _toc.value = mappedChapters

            val imageMap = getResourcesFromBook(book)
            val htmlWithImages = insertImageToHtml(imageMap, rawHtml)
            setRawHtml(htmlWithImages)

            return htmlWithImages
        }

//        FileInputStream(file).use { inputStream ->
//            val book = EpubReader().readEpub(inputStream)
//
//            val spine = book.spine
//            if (spine.spineReferences.isEmpty()) return ""
//            val rawHtml = buildString {
//                for ((index, spineRef) in spine.spineReferences.withIndex()) {
//                    val resource = spineRef.resource
//                    if (resource == null) {
//                        Log.e("EPUB", "Resource is null for spine index $index")
//                        continue
//                    }
//
//                    if (resource.data == null) {
//                        Log.e("EPUB", "Resource data is null for spine index $index")
//                        continue
//                    }
//
//                    val encoding = resource.inputEncoding ?: "utf-8"
//                    val content = try {
//                        String(resource.data, Charset.forName(encoding))
//                    } catch (e: Exception) {
//                        Log.w("EPUB", "Failed to decode with $encoding, falling back to UTF-8", e)
//                        try {
//                            String(resource.data, Charsets.UTF_8)
//                        } catch (e2: Exception) {
//                            Log.e("EPUB", "Fallback to UTF-8 also failed", e2)
//                            "<p>[ОШИБКА ЗАГРУЗКИ ГЛАВЫ $index]</p>"
//                        }
//                    }
//                    append(content)
//
//                }
//
//            }
//
//            Log.d("COUNT REFERENCES", "${spine.spineReferences.count()}")
//
//            val imageMap = getResourcesFromBook(book)
//            val htmlWithImages = insertImageToHtml(imageMap, rawHtml)
//            setRawHtml(htmlWithImages)
//
//            return htmlWithImages
//        }
    }

    private fun loadTxtHtml(file: File): String {
        return file.readText().replace("\n", "<br>")
    }

    private fun loadFb2Html(file: File): String { // TODO Chapters don't work in reader
        return try {

            fb2ParagraphCounter = 0
            mappedFb2Chapters.clear()
            val dbChapters = _toc.value

            val factory = DocumentBuilderFactory.newInstance()
            val builder = factory.newDocumentBuilder()
            val doc = builder.parse(file)

            val imageMap = mutableMapOf<String?, String>()
            val binaries = doc.getElementsByTagName("binary")
            for (i in 0 until binaries.length) {
                val binary = binaries.item(i) as Element
                val id = binary.getAttribute("id")
                val contentType = binary.getAttribute("content-type")
                val base64Data = binary.textContent.trim().replace("\n", "").replace("\r", "")
                imageMap[id] = "data:$contentType;base64, $base64Data"
            }

            val bodyList = doc.getElementsByTagName("body")
            val htmlResult = StringBuilder()

            for (i in 0 until bodyList.length) {
                val body = bodyList.item(i)
                htmlResult.append(convertNodeToHtml(body, imageMap, dbChapters))
            }
            htmlResult.toString()
        } catch (e: Exception) {
            Log.e("FB2_parser", "Error parsing Fb2", e)
            "Error parsing Fb2: ${e.message}"
        }


    }

    private fun wrapInHtmlTemplate(content: String): String {
        var index = 0
        val tagRegex = Regex("<(p|h[1-6])(>|\\s+[^>]*>)")

        val indexedContent = content.replace(tagRegex) { matchResult ->
            val tagName = matchResult.groupValues[1]
            val attributes = matchResult.groupValues[2]

            "<$tagName data-idx=\"${index++}\"$attributes"
        }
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
                </style>
            </head>
            <body>
                $indexedContent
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
                val base64 =
                    android.util.Base64.encodeToString(res.data, android.util.Base64.NO_WRAP)
                val mime = res.mediaType.name
                val fileName = res.href

                fileName to "data:$mime;base64,$base64"
            }

        return imageMap
    }

    fun insertImageToHtml(imageMap: Map<String?, String>, html: String): String {
        val imgRegex = Regex(
            """(?:<img[^>]+src=|<image[^>]+xlink:href=)["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )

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
        plainTextCache =
            android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_LEGACY).toString()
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

    private var fb2ParagraphCounter = 0
    private val mappedFb2Chapters = mutableListOf<Chapter>()

    private fun convertNodeToHtml(node: Node, imageMap: Map<String?, String>, dbChapters: List<Chapter>): String {
        val sb = StringBuilder()

        val children = node.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i)

            when (child.nodeName) {
                "section" -> {
                    val titleNode = (child as? Element)?.getElementsByTagName("title")?.item(0)
                    val titleText = titleNode?.textContent?.trim() ?: ""

                    dbChapters.find { it.title == titleText }?.let { chapter ->
                        mappedFb2Chapters.add(chapter.copy(chapterIndex = fb2ParagraphCounter))
                    }

                    sb.append("<section>").append(convertNodeToHtml(child, imageMap, dbChapters)).append("</section>")
                }
                "p", "title" -> {
                    val tag = if (child.nodeName == "p") "p" else "h2"
                    sb.append("<$tag>").append(convertNodeToHtml(child, imageMap, dbChapters)).append("</$tag>")
                    fb2ParagraphCounter++
                }

                "strong" -> {
                    sb.append("<b>").append(convertNodeToHtml(child, imageMap, dbChapters)).append("</b>")
                }

                "emphasis" -> {
                    sb.append("<i>").append(convertNodeToHtml(child, imageMap, dbChapters)).append("</i>")
                }

                "empty-line" -> {
                    sb.append("<br/>")
                }

                "image" -> {
                    val href = (child as Element).getAttribute("l:href")
                        ?: child.getAttribute("xlink:href")
                    val cleanHref = href.replace("#", "")
                    val base64 = imageMap[cleanHref]
                    if (base64 != null) {
                        sb.append("<img src=\"$base64\" />")
                    }
                }

                "cite" -> {
                    sb.append("<blockquote style='font-style: italic; border-left: 2px solid #ccc; padding-left: 10px;'>")
                        .append(convertNodeToHtml(child, imageMap, dbChapters))
                        .append("</blockquote>")
                }

                "#text" -> {
                    sb.append(child.nodeValue)
                }

                else -> {
                    if (child.hasChildNodes()) {
                        sb.append(convertNodeToHtml(child, imageMap, dbChapters))
                    } else if (child.nodeName == "#text") {
                        sb.append(child.nodeValue)
                    }
                }
            }
        }
        return sb.toString()
    }

    private val _savedParagraphIndex = MutableStateFlow(0)
    val savedParagraphIndex: StateFlow<Int> = _savedParagraphIndex

    private val _savedPercent = MutableStateFlow(0f)
    val savedPercent: StateFlow<Float> = _savedPercent

    val _progressLoaded = MutableStateFlow(false)
    val progressLoaded: StateFlow<Boolean> = _progressLoaded
    private var lastSavedProgress: ReadingProgress? = null

    fun saveProgress(bookId: Long, paragraphIndex: Int, percentage: Float) {

        viewModelScope.launch(Dispatchers.IO) {
            val newProgress = ReadingProgress(
                bookId = bookId,
                chapterId = null,
                position = paragraphIndex.toString(),
                positionType = PositionType.PARAGRAPH_ID,
                percentage = percentage,
                updatedAt = System.currentTimeMillis()
            )

            if (lastSavedProgress?.position == newProgress.position &&
                Math.abs((lastSavedProgress?.percentage ?: 0f) - percentage) < 0.01) {
                return@launch
            }

            readingRepository.setProgress(newProgress)
            lastSavedProgress = newProgress
        }
    }

    private fun loadSavedProgress(bookId: Long) {
        viewModelScope.launch {
            val saved = readingRepository.getProgressForBook(bookId)
            lastSavedProgress = saved
            _progressLoaded.value = true
        }
    }

    private val _toc = MutableStateFlow<List<Chapter>>(emptyList())
    val toc: StateFlow<List<Chapter>> = _toc

    fun loadTableOfContents(bookId: Long) {
        viewModelScope.launch {
            try {
                bookRepository.observeChapters(bookId).collect {
                    _toc.value = it
                }
            } catch (e: Exception) {
                Log.e("ReaderViewModel", "Error loading TOC", e)
            }
        }
    }

//    fun getChapterPosition(chapter: Chapter): Int {
//
//    }


//    private var debounceSaveJob: Job? = null
//    fun onProgressChanged(bookId: Long, index: Int, percent: Float) {
//        lastPendingIndex = index
//        lastPendingPercent = percent
//
//        updateCurrentIndex(index, percent)
//
//        debounceSaveJob?.cancel()
//        debounceSaveJob = viewModelScope.launch {
//            delay(30000)
//            saveProgress(bookId, index, percent)
//        }
//    }

}