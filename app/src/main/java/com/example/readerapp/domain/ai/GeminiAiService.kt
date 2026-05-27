package com.example.readerapp.domain.ai

import android.content.Context
import com.example.readerapp.BuildConfig
import com.example.readerapp.R
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject


class GeminiAiService @Inject constructor(
    @ApplicationContext private val context: Context
): AiService {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-3-flash-preview",
        apiKey = BuildConfig.GEMINI_API_KEY,
        systemInstruction = content {
            text(context.getString(R.string.ai_system_instructions))
        }
    )

    override suspend fun ask(message: String, contextPrompt: String?): String? {
        return try {
            generativeModel.generateContent(message).text
        } catch (e: Exception) {
            context.getString(R.string.failed_to_contact_ai_assistant)
        }
    }

    override suspend fun summarize(text: String): String? {
        return try {
            generativeModel.generateContent(context.getString(R.string.summarize_text, text)).text
        } catch (e: Exception) {
            context.getString(R.string.failed_to_contact_ai_assistant)
        }
    }
}