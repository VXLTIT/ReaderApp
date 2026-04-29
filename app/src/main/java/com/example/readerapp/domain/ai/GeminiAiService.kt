package com.example.readerapp.domain.ai

import android.R.attr.text
import com.example.readerapp.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class GeminiAiService @Inject constructor(): AiService {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-3-flash-preview",
        apiKey = BuildConfig.GEMINI_API_KEY,
        systemInstruction = content {
            text("Ты — встроенный помощник в приложении для чтения книг. " +
                    "Твоя задача — отвечать ТОЛЬКО на вопросы, связанные с литературой, " +
                    "сюжетом книг, авторами и рекомендациями к чтению. " +
                    "Если пользователь спрашивает о чем-то другом (код, еда, новости), " +
                    "ты должен вежливо отказать и предложить обсудить книги.")
        }
    )

    override suspend fun ask(message: String, context: String?): String? {
        return try {
            generativeModel.generateContent(message).text
        } catch (e: Exception) {
            "Ошибка: не удалось связаться с ИИ-ассистентом: ${e.message}"
        }
    }

    override suspend fun summarize(text: String): String? {
        return try {
            generativeModel.generateContent("Summarize: $text").text
        } catch (e: Exception) {
            "Ошибка: не удалось связаться с ИИ-ассистентом: ${e.message}"
        }
    }
}