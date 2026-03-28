package com.example.readerapp.domain.parser

import android.util.Base64
import android.util.Xml
import com.example.readerapp.domain.model.Fb2Metadata
import org.apache.commons.io.FileUtils
import org.apache.commons.io.FileUtils.openInputStream
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

class Fb2InfoParser(
    private val fb2File: File
) {
    fun parseMetadata(): Fb2Metadata? {

        try {
            val inputStream = openInputStream(fb2File)

            val parser = Xml.newPullParser()
            parser.setInput(inputStream, "UTF-8")

            var title: String? = null
            val authors = mutableListOf<String>()
            var description: String? = null
            var language: String? = null
            var publisher: String? = null
            var date: String? = null
            var identifier: String? = null
            var subject: String? = null
            var rights: String? = null

            var firstName: String? = null
            var lastName: String? = null

//        val chapters = mutableListOf<Fb2Chapter>()
//        val images = mutableMapOf<String, Bitmap>()

            var currentParagraphs = mutableListOf<String>()
            var currentTitle: String? = null

            var event = parser.eventType

            while (event != XmlPullParser.END_DOCUMENT) {

                if (event == XmlPullParser.START_TAG) {

                    when (parser.name) {

                        "book-title" -> title = parser.nextText()

                        "genre" -> subject = parser.nextText()

                        "lang" -> language = parser.nextText()

                        "publisher" -> publisher = parser.nextText()

                        "year", "date" -> date = parser.nextText()

                        "id" -> identifier = parser.nextText()

                        "copyright" -> rights = parser.nextText()

                        "first-name" -> firstName = parser.nextText()

                        "last-name" -> lastName = parser.nextText()

                        "annotation" -> description = readAnnotation(parser)

                        "section" -> {
                            currentParagraphs = mutableListOf()
                            currentTitle = null
                        }

                        "title" -> currentTitle = readTitle(parser)

                    }
                }

                if (event == XmlPullParser.END_TAG) {

                    if (parser.name == "author") {

                        val name = listOfNotNull(firstName, lastName).joinToString(" ")

                        if (name.isNotBlank()) authors.add(name)

                        firstName = null
                        lastName = null
                    }

                }

                event = parser.next()
            }

            val metadata = Fb2Metadata(
                title,
                authors,
                description,
                language,
                publisher,
                date,
                identifier,
                subject,
                rights
            )


            return metadata

        } catch (e: Exception) {
            return null
        }
    }
    private fun readAnnotation(parser: XmlPullParser): String {

        val text = StringBuilder()

        var event = parser.next()

        while (!(event == XmlPullParser.END_TAG && parser.name == "annotation")) {

            if (event == XmlPullParser.START_TAG && parser.name == "p") {
                text.append(parser.nextText()).append("\n\n")
            }

            event = parser.next()
        }

        return text.toString()
    }

    private fun readTitle(parser: XmlPullParser): String {

        var title: String? = null

        var event = parser.next()

        while (!(event == XmlPullParser.END_TAG && parser.name == "title")) {

            if (event == XmlPullParser.START_TAG && parser.name == "p") {
                title = parser.nextText()
            }

            event = parser.next()
        }

        return title ?: ""
    }


    fun extractCoverImage(): InputStream? {

        val parser = Xml.newPullParser()
        parser.setInput(FileUtils.openInputStream(fb2File), "UTF-8")

        var coverId: String? = null
        val binaries = mutableMapOf<String, ByteArray>()

        var event = parser.eventType

        while (event != XmlPullParser.END_DOCUMENT) {

            if (event == XmlPullParser.START_TAG) {

                when (parser.name) {

                    "coverpage" -> {
                        coverId = readCoverId(parser)
                    }

                    "binary" -> {

                        val id = parser.getAttributeValue(null, "id")
                        val base64 = parser.nextText()

                        if (id != null) {
                            val bytes = Base64.decode(base64, Base64.DEFAULT)
                            binaries[id] = bytes
                        }
                    }
                }
            }

            event = parser.next()
        }

        val bytes = coverId?.let { binaries[it] }

        return bytes?.inputStream()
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

    private fun openInputStream(file: File): InputStream {

        if (file.extension.lowercase() == "zip") {

            val zip = ZipInputStream(FileInputStream(file))
            var entry = zip.nextEntry

            while (entry != null) {

                if (entry.name.endsWith(".fb2")) {
                    return zip
                }

                entry = zip.nextEntry
            }
        }

        return FileInputStream(file)
    }
}