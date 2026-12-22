package com.notes.notes.api.ai.ollama

import com.notes.notes.api.ai.AiProviderException
import com.notes.notes.api.ai.LlmProvider
import com.notes.notes.api.ai.ollama.model.OllamaRequest
import com.notes.notes.api.ai.ollama.model.OllamaResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
@ConditionalOnProperty(
    name = ["ai.provider"],
    havingValue = "ollama"
)
class OllamaService(
    @Qualifier("ollamaRestClient")
    private val ollamaRestClient: RestClient,
    @Value("\${ollama.model}")
    private val model: String
) : LlmProvider {

    private val logger = LoggerFactory.getLogger(OllamaService::class.java)

    override fun generate(prompt: String): String {
        val request = OllamaRequest(
            model = model,
            prompt = prompt,
            stream = false
        )

        try {
            val response = ollamaRestClient.post()
                .uri("/api/generate")
                .body(request)
                .retrieve()
                .body(OllamaResponse::class.java)
                ?: throw AiProviderException("Ollama returned an empty response")

            return response.response

        } catch (exception: AiProviderException) {
            throw exception
        } catch (exception: Exception) {
            logger.error("Ollama request failed", exception)
            throw AiProviderException("AI provider request failed", exception)
        }
    }
}