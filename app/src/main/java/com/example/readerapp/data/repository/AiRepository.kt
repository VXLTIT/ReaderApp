package com.example.readerapp.data.repository

import com.example.readerapp.domain.ai.AiService
import com.example.readerapp.domain.ai.GeminiAiService
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepository @Inject constructor(
    private val aiService: AiService,
) {
    suspend fun ask(message: String, messageContext: String?): String? =
        aiService.ask(message, null)

    suspend fun summarize(text: String): String? =
        aiService.summarize(text)
}