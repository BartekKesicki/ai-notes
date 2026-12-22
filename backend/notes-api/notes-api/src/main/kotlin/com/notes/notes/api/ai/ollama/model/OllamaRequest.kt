package com.notes.notes.api.ai.ollama.model

data class OllamaRequest(
    val model: String,
    val prompt: String,
    val stream: Boolean = false
)