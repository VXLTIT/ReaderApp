package com.example.readerapp.data.repository

import android.util.Log
import com.example.readerapp.domain.parser.OpdsParser
import com.example.readerapp.domain.model.OpdsFeed
import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import javax.inject.Inject

@ActivityRetainedScoped
class OpdsRepository @Inject constructor() {
    private val client = OkHttpClient()

    suspend fun loadFeed(url: String): Result<OpdsFeed> = withContext(Dispatchers.IO) {
        runCatching {
            val xml = fetchXml(url)
            OpdsParser.parse(xml)
        }
    }

    private fun fetchXml(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "My OPDS Reader App")
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) {
            throw IOException("HTTP ${response.code}: ${response.message}")
        }

        val xml = response.body?.string() ?: throw IOException("Пустой ответ")

        Log.d("XMLLLLLLL From siteeeee", "Получен XML:\n $xml")

        return xml
    }
}