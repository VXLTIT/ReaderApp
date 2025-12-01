package com.example.readerapp.domain.parser

import android.util.Xml
import com.example.readerapp.domain.model.EpubMetadata
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipFile

class EpubInfoParser(
    private val epubFile: File,
) {
    fun extractEpubMetadata(): EpubMetadata? {
        return try {
            ZipFile(epubFile).use { zip ->
                val opfPath = findOpfPath(zip) ?: return null
                parseMetadata(zip, opfPath)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --- НОВАЯ функция: только обложка ---
    fun extractCoverImage(): InputStream? {
        return try {
            ZipFile(epubFile).use { zip ->
                val opfPath = findOpfPath(zip) ?: return null
                extractCoverStream(zip, opfPath)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --- Вспомогательные методы (без изменений) ---
    private fun findOpfPath(zip: ZipFile): String? {
        val containerEntry = zip.getEntry("META-INF/container.xml") ?: return null
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(zip.getInputStream(containerEntry), "UTF-8")
        }

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG &&
                parser.name == "rootfile" &&
                parser.getAttributeValue(null, "media-type") == "application/oebps-package+xml"
            ) {
                return parser.getAttributeValue(null, "full-path")
            }
            parser.next()
        }
        return null
    }

    private fun parseMetadata(zip: ZipFile, opfPath: String): EpubMetadata {
        val opfEntry = zip.getEntry(opfPath) ?: throw IllegalStateException("OPF not found")
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(zip.getInputStream(opfEntry), "UTF-8")
        }

        val dcNamespace = "http://purl.org/dc/elements/1.1/"

        var title: String? = null
        val authors = mutableListOf<String>()
        var description: String? = null
        var language: String? = null
        var publisher: String? = null
        var date: String? = null
        var identifier: String? = null
        var subject: String? = null

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                val ns = parser.namespace
                val name = parser.name

                when {
                    ns == dcNamespace && name == "title" -> {
                        title = parser.nextText().trim().takeIf { it.isNotEmpty() }
                    }
                    ns == dcNamespace && name == "creator" -> {
                        val author = parser.nextText().trim()
                        if (author.isNotEmpty()) authors.add(author)
                    }
                    ns == dcNamespace && name == "description" -> {
                        description = parser.nextText().trim().takeIf { it.isNotEmpty() }
                    }
                    ns == dcNamespace && name == "language" -> {
                        language = parser.nextText().trim().takeIf { it.isNotEmpty() }
                    }
                    ns == dcNamespace && name == "publisher" -> {
                        publisher = parser.nextText().trim().takeIf { it.isNotEmpty() }
                    }
                    ns == dcNamespace && name == "date" -> {
                        date = parser.nextText().trim().takeIf { it.isNotEmpty() }
                    }
                    ns == dcNamespace && name == "identifier" -> {
                        identifier = parser.nextText().trim().takeIf { it.isNotEmpty() }
                    }
                    ns == dcNamespace && name == "subject" -> {
                        subject = parser.nextText().trim().takeIf { it.isNotEmpty() }
                    }
                }
            }
            parser.next()
        }

        return EpubMetadata(
            title = title,
            authors = authors,
            description = description,
            language = language,
            publisher = publisher,
            date = date,
            identifier = identifier,
            subject = subject,
            rights = null,
        )
    }

    private fun extractCoverStream(zip: ZipFile, opfPath: String): InputStream? {
        val opfEntry = zip.getEntry(opfPath) ?: return null
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(zip.getInputStream(opfEntry), "UTF-8")
        }

        val opfNamespace = "http://www.idpf.org/2007/opf"
        var coverId: String? = null
        val manifestItems = mutableMapOf<String, String>()

        // Проход 1: meta name="cover"
        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                if (parser.namespace == opfNamespace && parser.name == "meta") {
                    if (parser.getAttributeValue(null, "name") == "cover") {
                        coverId = parser.getAttributeValue(null, "content")
                        break
                    }
                }
            }
            parser.next()
        }

        // Проход 2: manifest
        val parser2 = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(zip.getInputStream(opfEntry), "UTF-8")
        }

        while (parser2.eventType != XmlPullParser.END_DOCUMENT) {
            if (parser2.eventType == XmlPullParser.START_TAG && parser2.name == "item") {
                val id = parser2.getAttributeValue(null, "id")
                val href = parser2.getAttributeValue(null, "href")
                val properties = parser2.getAttributeValue(null, "properties")

                if (id != null && href != null) {
                    manifestItems[id] = href
                    if (properties?.contains("cover-image") == true) {
                        coverId = id
                    }
                }
            }
            parser2.next()
        }

        val href = coverId?.let { manifestItems[it] } ?: return null
        val opfDir = opfPath.substringBeforeLast("/", "")
        val coverPath = if (opfDir.isEmpty()) href else "$opfDir/$href".replace("//", "/")

        val entry = zip.getEntry(coverPath) ?: return null

        // Загружаем в память, чтобы InputStream был независимым
        return zip.getInputStream(entry).use { input ->
            ByteArrayInputStream(input.readBytes())
        }
    }

}