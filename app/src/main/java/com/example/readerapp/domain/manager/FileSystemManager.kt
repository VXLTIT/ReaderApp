package com.example.readerapp.domain.manager

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.example.readerapp.data.model.BookFormat
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class FileSystemManager(
    private val context: Context,
    private val booksDirName: String,
    private val imagesDirName: String
) {


    private val booksDirPath = File(context.filesDir, "books")
    private val imagesDirPath = File(context.filesDir, "images")

    init {
        booksDirPath.mkdirs()
        imagesDirPath.mkdirs()
    }


    fun getBookFile(filePath: String): File {
        return File(booksDirPath, filePath)
    }

    fun getBooksDir(): File = booksDirPath

    fun isBookExists(filePath: String): Boolean {
        return File(booksDirPath, filePath).exists()
    }

    fun copyBookFromUri(uri: Uri): String? {
        val contentResolver: ContentResolver = context.contentResolver
        val extension = getExtensionFromUri(uri)

        val uniqueName = generateUniqueFilename(extension)

        val targetFile = File(booksDirPath, uniqueName)

        contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(targetFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }

        return targetFile.name
    }

    fun copyBookFromUri(uri: Uri, suggestedName: String): String? {
        val contentResolver: ContentResolver = context.contentResolver
        val safeName = sanitizeFilename(suggestedName.ifEmpty {"no_name_book"})

        val targetFile = File(booksDirPath, safeName)

        contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(targetFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }

        return targetFile.name
    }

    private fun getExtensionFromUri(uri: Uri): String? {
        val mimeType = context.contentResolver.getType(uri)
        mimeType?.let { type ->
            if (type == "application/epub+zip") return "epub"
            if (type == "application/pdf") return "pdf"
            if (type == "text/plain") return "txt"

            return MimeTypeMap.getSingleton().getExtensionFromMimeType(type)
        }

        uri.path?.let { path ->
            val dotIndex = path.lastIndexOf('.')
            if (dotIndex != -1) {
                return path.substring(dotIndex + 1).lowercase()
            }
        }

        return null
    }

    fun getFileSizeFromUri(uri: Uri): Long? {
        return context.contentResolver.query(uri, null, null, null, null)?.use {
            cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst() && sizeIndex != 1) {
                cursor.getLong(sizeIndex)
            } else null
        }
    }

    private fun generateUniqueFilename(extension: String? = null): String {
        val baseName = UUID.randomUUID().toString().replace("-", "")
        return if (!extension.isNullOrBlank()) {
            "$baseName.$extension"
        } else {
            baseName
        }
    }


    fun getFileNameFromUri(uri: Uri): String {
        var name = "book"
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst() && nameIndex >= 0) {
                name = it.getString(nameIndex)
            }
        }
        return name
    }

    fun getMimeType(uri: Uri): String? {
        return context.contentResolver.getType(uri)
            ?: uri.path?.let { path ->
                MimeTypeMap.getFileExtensionFromUrl(path)
                    ?.let { ext -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) }
            }
    }

    fun deleteBook(filePath: String) {
        File(booksDirPath, filePath).delete()
    }

    private fun sanitizeFilename(name: String): String {
        return name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
    }

    fun computeFileHash(file: File): String {
        val md = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { fis ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (fis.read(buffer).also { bytesRead = it } != -1) {
                md.update(buffer, 0, bytesRead)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    fun getFullImagePath(fileName: String): String {
        val coverFile = File(imagesDirPath, fileName)
        return coverFile.absolutePath
    }

    fun saveCoverImage(coverStream: java.io.InputStream): File? {
        return try {
            val coverFileName = "${generateUniqueFilename()}.jpg" // ← всегда jpg
            val coverFile = File(imagesDirPath, coverFileName)

            coverStream.use { input ->
                FileOutputStream(coverFile).use { output ->
                    input.copyTo(output)
                }
            }

            coverFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun saveCoverBitmapImage(coverBitmap: Bitmap): File? {
        val coverFileName = "${generateUniqueFilename()}.png"
        val coverFile = File(imagesDirPath, coverFileName)


        FileOutputStream(coverFile).use { out ->
            coverBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        return coverFile
    }

    fun deleteCover(path: String) {
        File(imagesDirPath, path).delete()
    }


}