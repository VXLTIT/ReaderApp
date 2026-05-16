package com.example.readerapp.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject

@ActivityRetainedScoped
class BookDownloadRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val client = OkHttpClient()

    suspend fun downloadBookToUri(url: String, suggestedTitle: String?): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                Log.d("DownloadRepo", "Ошибка скачивания: ${response.code}, ${response.message}")
                throw IOException("HTTP ${response.code}: ${response.message}")
            }

            val mimeType = response.body?.contentType()?.toString()
                ?: response.header("Content-Type")
                ?: "application/octet-stream"

            val bytes = response.body?.bytes() ?: throw IOException("Empty response body")

            val ext = when {
                mimeType.contains("application/epub+zip", ignoreCase = true) -> "epub"
                mimeType.contains("application/fb2+zip", ignoreCase = true) -> "fb2.zip"
                mimeType.contains("application/x-fb2+zip", ignoreCase = true) -> "fb2.zip"
                mimeType.contains("application/fb2", ignoreCase = true) -> "fb2"
                mimeType.contains("application/x-mobipocket-ebook", ignoreCase = true) -> "mobi"
                mimeType.contains("text/plain", ignoreCase = true) -> "txt"
                else -> {
                    if (url.endsWith("/fb2")) "fb2.zip"
                    else if (url.endsWith("/epub")) "epub"
                    else MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "bin"
                }
            }

            val safeTitle = suggestedTitle
                ?.replace(Regex("[^a-zA-Z0-9\\s]"), "_")
                ?.take(50)
                ?: "downloaded_book"

            val tempFileName = "${safeTitle}.$ext"
            val tempFile = File(context.cacheDir, "opds_dl_${System.currentTimeMillis()}_$tempFileName")

            FileOutputStream(tempFile).use { output ->
                output.write(bytes)
            }
            Log.d("DownloadRepo", "Скачано ${bytes.size} байт")
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )
        }
    }

}