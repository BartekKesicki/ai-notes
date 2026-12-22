package com.notes.notes.api.ai.ollama.model

data class OllamaResponse(
    val model: String,
    val response: String,
    val done: Boolean
)