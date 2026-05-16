package com.example.readerapp.domain.parser

import android.util.Log
import com.example.readerapp.domain.model.OpdsEntry
import com.example.readerapp.domain.model.OpdsFeed
import com.example.readerapp.domain.model.OpdsLink
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

private val formatPriority = mapOf(
    "application/epub+zip" to 1,
    "application/fb2+zip" to 2,
    "application/x-mobipocket-ebook" to 3,
    "application/pdf" to 4,
    "application/rtf+zip" to 5,
    "application/txt+zip" to 6
)

object OpdsParser {
    fun parse(xml: String): OpdsFeed {
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        val fixedXml = xml
            .replace(Regex("[‘’]"), "\"")
            .replace(Regex("style=([^\"']\\S*)"), "style=\"$1\"")
        parser.setInput(fixedXml.byteInputStream(), "UTF-8")

        var eventType = parser.eventType
        var feedTitle = "Каталог"
        val entries = mutableListOf<OpdsEntry>()
        var currentEntry: OpdsEntry? = null
        var currentTag = ""
        val authors = mutableListOf<String>()
        val categories = mutableListOf<String>()
        var nextLink: String? = null
        var selfLink: String? = null

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name
                    when (parser.name) {
                        "entry" -> {
                            currentEntry = OpdsEntry()
                            authors.clear()
                            categories.clear()
                        }
                        "link" -> {
                            val rel = parser.getAttributeValue(null, "rel")
                            val type = parser.getAttributeValue(null, "type")
                            val href = parser.getAttributeValue(null, "href")
                            val opdsLink =
                                OpdsLink(href, type, rel, parser.getAttributeValue(null, "title"))

                            when {
                                rel?.contains("acquisition") == true || type in formatPriority.keys -> {
                                    val currentDownloads =
                                        (currentEntry?.allDownloadLinks ?: emptyList()) + opdsLink
                                    currentEntry =
                                        currentEntry?.copy(allDownloadLinks = currentDownloads)

                                    val newPriority = formatPriority[type] ?: 99

                                    val currentDownloadHref = currentEntry?.downloadLink
                                    val oldPriority = currentEntry?.allDownloadLinks
                                        ?.find { it.href == currentDownloadHref }
                                        ?.let { formatPriority[it.type] } ?: 100

                                    if (newPriority < oldPriority) {
                                        currentEntry = currentEntry?.copy(downloadLink = href)
                                    }
                                }
                                rel == "related" -> {
                                    val currentRelated = (currentEntry?.relatedLinks ?: emptyList()) + opdsLink
                                    currentEntry = currentEntry?.copy(relatedLinks = currentRelated)
                                }
                                rel == "subsection" || rel == "collection"||
                                rel == "http://opds-spec.org/subsection" ||
                                type == "application/atom+xml;profile=opds-catalog" -> {
                                    currentEntry = currentEntry?.copy(navigationLink = href)
                                }
                            }



//                            if (href == null) {
//                            } else {
//                                when {
//                                    rel == "http://opds-spec.org/acquisition" ||
//                                            type == "application/epub+zip" ||
//                                            type == "application/fb2+zip" ||
//                                            type == "application/x-mobipocket-ebook" -> {
//                                        if (currentEntry?.downloadLink == null) {
//                                            currentEntry = currentEntry?.copy(downloadLink = href)
//                                        }
//                                    }
//
//                                    rel == "subsection" ||
//                                    rel == "collection" ||
//                                    rel == "http://opds-spec.org/subsection" ||
//                                    type == "application/atom+xml;profile=opds-catalog" ||
//                                    type == "application/atom+xml" ||
//                                    type == "text/html" -> {
//
//                                        if (currentEntry?.navigationLink == null) {
//                                            currentEntry = currentEntry?.copy(navigationLink = href)
//                                        }
//                                    }
//                                    else -> {
//                                    }
//                                }
//                            }
                        }
                    }
                }

                XmlPullParser.TEXT -> {
                    val text = parser.text.trim()
                    if (text.isNotEmpty()) {
                        when (currentTag) {
                            "title" -> {
                                if (currentEntry != null) {
                                    currentEntry = currentEntry.copy(title = text)
                                } else {
                                    feedTitle = text
                                }
                            }
                            "name" -> authors.add(text)
                            "summary" -> {
                                currentEntry?.let { entry ->
                                    currentEntry = entry.copy(summary = text)
                                }
                            }
                            "id" -> {
                                currentEntry?.let { entry ->
                                    currentEntry = entry.copy(id = text)
                                }
                            }
                            "category" -> {
                                val term = parser.getAttributeValue(null, "term")
                                if (!term.isNullOrBlank()) {
                                    categories.add(term)
                                }
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    if (parser.name == "entry") {
                        currentEntry?.let { entry ->
                            val finalEntry = entry.copy(
                                authors = authors.toList(),
                                categories = categories.toList()
                            )

                            Log.d("log from opdsParser", "Распаршена запись: ${finalEntry.title}")
                            Log.d("log from opdsParser", "  navigationLink = ${finalEntry.navigationLink}")
                            Log.d("log from opdsParser", "  downloadLink   = ${finalEntry.downloadLink}")
                            Log.d("log from opdsParser", "  authors        = ${finalEntry.authors}")

                            entries.add(finalEntry)
                        }
                        authors.clear()
                        categories.clear()
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }

        return OpdsFeed(
            title = feedTitle,
            entries = entries,
            nextLink = nextLink,
            selfLink = selfLink
        )
    }
}