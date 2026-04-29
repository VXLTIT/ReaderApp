package com.example.readerapp.domain.ai

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

interface AiService {
    suspend fun summarize(text: String): String?
    suspend fun ask(message: String, context: String?): String?
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AiModule {
    @Binds
    abstract fun bindAiService(
        impl: GeminiAiService
    ): AiService
}