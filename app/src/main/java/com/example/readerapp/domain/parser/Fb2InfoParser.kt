package com.example.readerapp.domain.parser

import android.util.Base64
import android.util.Xml
import com.example.readerapp.data.model.ParsedChapter
import com.example.readerapp.domain.model.Fb2Metadata
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

class Fb2InfoParser(
    private val file: File
) {

    private val fb2Bytes: ByteArray by lazy {
        file.readBytes()
    }

    public fun parseMetadata(): Fb2Metadata {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(FileInputStream(file), "UTF-8")
        }

        val fb2Ns = "http://www.gribuser.ru/xml/fictionbook/2.0"

        var tiTitle: String? = null
        val tiAuthors = mutableListOf<String>()
        var tiLang: String? = null
        var tiAnnotation: String? = null
        val tiGenres = mutableListOf<String>()

        val diAuthors = mutableListOf<String>()
        var diDate: String? = null
        var diId: String? = null

        var piPublisher: String? = null
        var piYear: String? = null

        var currentSection: String? = null

        var firstName: String? = null
        var lastName: String? = null

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {

            if (parser.eventType == XmlPullParser.START_TAG) {

                val ns = parser.namespace
                val name = parser.name

                if (ns == fb2Ns) {

                    when (name) {
                        "title-info" -> currentSection = "title-info"
                        "document-info" -> currentSection = "document-info"
                        "publish-info" -> currentSection = "publish-info"
                    }

                    when (name) {

                        "book-title" -> {
                            val text = safeNextText(parser)
                            if (currentSection == "title-info") tiTitle = text
                        }

                        "genre" -> {
                            safeNextText(parser)?.let {
                                if (currentSection == "title-info") tiGenres.add(it)
                            }
                        }

                        "lang" -> {
                            val text = safeNextText(parser)
                            if (currentSection == "title-info") tiLang = text
                        }

                        "annotation" -> {
                            if (currentSection == "title-info") {
                                tiAnnotation = readAnnotation(parser)
                            }
                        }

                        "publisher" -> {
                            if (currentSection == "publish-info") {
                                piPublisher = safeNextText(parser)
                            }
                        }

                        "year", "date" -> {
                            val text = safeNextText(parser)
                            when (currentSection) {
                                "publish-info" -> piYear = text
                                "document-info" -> diDate = text
                            }
                        }

                        "id" -> {
                            if (currentSection == "document-info") {
                                diId = safeNextText(parser)
                            }
                        }

                        "first-name" -> firstName = safeNextText(parser)
                        "last-name" -> lastName = safeNextText(parser)
                    }
                }
            }

            if (parser.eventType == XmlPullParser.END_TAG &&
                parser.name == "author"
            ) {

                val name = listOfNotNull(
                    firstName?.takeIf { it.isNotBlank() },
                    lastName?.takeIf { it.isNotBlank() }
                ).joinToString(" ")

                if (name.isNotBlank()) {
                    when (currentSection) {
                        "title-info" -> tiAuthors.add(name)
                        "document-info" -> diAuthors.add(name)
                    }
                }

                firstName = null
                lastName = null
            }

            if (parser.eventType == XmlPullParser.END_TAG) {
                when (parser.name) {
                    "title-info", "document-info", "publish-info" -> {
                        currentSection = null
                    }
                }
            }

            parser.next()
        }


        val finalTitle = tiTitle
        val finalAuthors = if (tiAuthors.isNotEmpty()) tiAuthors else diAuthors
        val finalLang = tiLang
        val finalDescription = tiAnnotation
        val finalPublisher = piPublisher
        val finalDate = piYear ?: diDate
        val finalId = diId
        val finalSubject = tiGenres.joinToString(", ")

        return Fb2Metadata(
            title = finalTitle,
            authors = finalAuthors,
            description = finalDescription,
            language = finalLang,
            publisher = finalPublisher,
            date = finalDate,
            identifier = finalId,
            subject = finalSubject,
            rights = null
        )
    }
    fun extractCoverImage(): InputStream? {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(fb2Bytes), "UTF-8")

        var coverId: String? = null
        val binaries = mutableMapOf<String, ByteArray>()

        var event = parser.eventType

        while (event != XmlPullParser.END_DOCUMENT) {

            if (event == XmlPullParser.START_TAG) {
                when (parser.name) {

                    "coverpage" -> coverId = readCoverId(parser)

                    "binary" -> {
                        val id = parser.getAttributeValue(null, "id")
                        val base64 = parser.nextText()

                        if (id != null) {
                            binaries[id] = Base64.decode(base64, Base64.DEFAULT)
                        }
                    }
                }
            }

            event = parser.next()
        }

        return coverId?.let { binaries[it] }?.inputStream()
    }

    private fun safeNextText(parser: XmlPullParser): String? {
        return try {
            parser.nextText().trim().takeIf { it.isNotEmpty() }
        } catch (e: Exception) {
            null
        }
    }

    private fun readAnnotation(parser: XmlPullParser): String {
        val result = StringBuilder()

        var event = parser.next()

        while (!(event == XmlPullParser.END_TAG && parser.name == "annotation")) {

            if (event == XmlPullParser.TEXT) {
                result.append(parser.text)
            }

            event = parser.next()
        }

        return result.toString().trim()
    }

    private fun readCoverId(parser: XmlPullParser): String? {
        var coverId: String? = null
        var event = parser.next()

        while (!(event == XmlPullParser.END_TAG && parser.name == "coverpage")) {

            if (event == XmlPullParser.START_TAG && parser.name == "image") {

                val href =
                    parser.getAttributeValue("http://www.w3.org/1999/xlink", "href")
                        ?: parser.getAttributeValue(null, "l:href")
                        ?: parser.getAttributeValue(null, "href")

                if (href != null && href.startsWith("#")) {
                    coverId = href.substring(1)
                }
            }

            event = parser.next()
        }

        return coverId
    }

    fun parseChapters(): List<ParsedChapter> {
        val chapters = mutableListOf<ParsedChapter>()
        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(file)
        val sections = doc.getElementsByTagName("section")

        for (i in 0 until sections.length) {
            val section = sections.item(i) as org.w3c.dom.Element
            val titleNode = section.getElementsByTagName("title").item(0)
            if (titleNode != null) {
                chapters.add(ParsedChapter(
                    title = titleNode.textContent.trim(),
                    href = "section_$i",
                    index = i
                ))            }
        }
        return chapters
    }
}