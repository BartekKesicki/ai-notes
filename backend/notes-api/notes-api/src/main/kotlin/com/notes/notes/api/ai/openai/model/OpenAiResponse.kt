
package com.notes.notes.api.ai.openai.model

data class OpenAiResponse(
    val output: List<OutputItem> = emptyList()
) {
    data class OutputItem(
        val type: String? = null,
        val content: List<ContentItem> = emptyList()
    )

    data class ContentItem(
        val type: String? = null,
        val text: String? = null
    )

    fun extractText(): String =
        output
            .filter { it.type == "message" }
            .flatMap { it.content }
            .filter { it.type == "output_text" }
            .mapNotNull { it.text }
            .joinToString("\n")
}
