package com.notes.notes.api.ai

interface LlmProvider {
    fun generate(prompt: String): String
}