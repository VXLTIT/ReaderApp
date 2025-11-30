package com.example.readerapp.domain.parser

import android.util.Xml
import com.example.readerapp.domain.model.EpubMetadata
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

class EpubMetadataParser(
    private val epubFile: File
) {
    fun extractEpubMetadata(): EpubMetadata? {
        return try {
            ZipFile(epubFile).use { zip ->
                // 1. Найти путь к content.opf через container.xml
                val containerEntry = zip.getEntry("META-INF/container.xml")
                    ?: return null

                val containerParser = Xml.newPullParser()
                containerParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
                containerParser.setInput(zip.getInputStream(containerEntry), "UTF-8")

                var opfPath: String? = null
                while (containerParser.eventType != XmlPullParser.END_DOCUMENT) {
                    if (containerParser.eventType == XmlPullParser.START_TAG &&
                        containerParser.name == "rootfile" &&
                        containerParser.getAttributeValue(null, "media-type") == "application/oebps-package+xml"
                    ) {
                        opfPath = containerParser.getAttributeValue(null, "full-path")
                        break
                    }
                    containerParser.next()
                }

                if (opfPath.isNullOrBlank()) return null

                // 2. Парсим content.opf
                val opfEntry = zip.getEntry(opfPath) ?: return null
                val opfParser = Xml.newPullParser()
                opfParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
                opfParser.setInput(zip.getInputStream(opfEntry), "UTF-8")

                val dcNamespace = "http://purl.org/dc/elements/1.1/"
                val opfNamespace = "http://www.idpf.org/2007/opf"

                var title: String? = null
                val authors = mutableListOf<String>()
                var description: String? = null
                var language: String? = null
                var publisher: String? = null
                var date: String? = null
                var identifier: String? = null
                var subject: String? = null

                while (opfParser.eventType != XmlPullParser.END_DOCUMENT) {
                    if (opfParser.eventType == XmlPullParser.START_TAG) {
                        val ns = opfParser.namespace
                        val name = opfParser.name

                        when {
                            ns == dcNamespace && name == "title" -> {
                                title = opfParser.nextText().trim().takeIf { it.isNotEmpty() }
                            }
                            ns == dcNamespace && name == "creator" -> {
                                val author = opfParser.nextText().trim()
                                if (author.isNotEmpty()) authors.add(author)
                            }
                            ns == dcNamespace && name == "description" -> {
                                description = opfParser.nextText().trim().takeIf { it.isNotEmpty() }
                            }
                            ns == dcNamespace && name == "language" -> {
                                language = opfParser.nextText().trim().takeIf { it.isNotEmpty() }
                            }
                            ns == dcNamespace && name == "publisher" -> {
                                publisher = opfParser.nextText().trim().takeIf { it.isNotEmpty() }
                            }
                            ns == dcNamespace && name == "date" -> {
                                date = opfParser.nextText().trim().takeIf { it.isNotEmpty() }
                            }
                            ns == dcNamespace && name == "identifier" -> {
                                identifier = opfParser.nextText().trim().takeIf { it.isNotEmpty() }
                            }
                            ns == dcNamespace && name == "subject" -> {
                                subject = opfParser.nextText().trim().takeIf { it.isNotEmpty() }
                            }
                        }
                    }
                    opfParser.next()
                }

                EpubMetadata(
                    title = title,
                    authors = authors,
                    description = description,
                    language = language,
                    publisher = publisher,
                    date = date,
                    identifier = identifier,
                    subject = subject,
                    rights = null
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}