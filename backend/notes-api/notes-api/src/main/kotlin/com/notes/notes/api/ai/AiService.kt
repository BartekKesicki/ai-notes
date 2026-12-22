package com.notes.notes.api.ai

import org.springframework.stereotype.Service

@Service
class AiService(
    private val llmProvider: LlmProvider
) {

    fun generate(prompt: String): String {
        return llmProvider.generate(prompt)
    }
}