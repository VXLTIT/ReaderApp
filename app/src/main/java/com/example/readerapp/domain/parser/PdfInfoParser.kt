package com.example.readerapp.domain.parser

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.readerapp.domain.model.PdfMetadata
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import java.io.File

class PdfInfoParser(
    private val context: Context,
    private val file: File) {

    fun extractPdfMetadata(): PdfMetadata {
        PDFBoxResourceLoader.init(context)

        val doc = PDDocument.load(file)
        val info = doc.documentInformation

        val metadata = PdfMetadata(
            title = info.title,
            author = info.author,
            subject = info.subject,
            keywords = info.keywords,
            creator = info.creator,
            producer = info.producer,
            creationDate = info.creationDate?.time.toString(),
            modificationDate = info.modificationDate?.time.toString(),
            trapped = info.trapped
        )

        doc.close()
        return metadata
    }

    fun extractCoverBitmap(): Bitmap? {
        return try {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)

            val page = renderer.openPage(0)

            val bmp = Bitmap.createBitmap(
                page.width,
                page.height,
                Bitmap.Config.ARGB_8888
            )

            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            page.close()
            renderer.close()
            pfd.close()

            bmp
        } catch (e: Exception) {
            null
        }
    }

    fun guessTitleFromPage(text: String): String? {
        val lines = text
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        return lines.firstOrNull { it.length in 3..80 }
    }
}