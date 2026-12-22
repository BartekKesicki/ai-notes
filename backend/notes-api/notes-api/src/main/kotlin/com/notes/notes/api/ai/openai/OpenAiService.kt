package com.notes.notes.api.ai.openai

import com.notes.notes.api.ai.AiProviderException
import com.notes.notes.api.ai.LlmProvider
import com.notes.notes.api.ai.openai.model.OpenAiRequest
import com.notes.notes.api.ai.openai.model.OpenAiResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty

@Service
@ConditionalOnProperty(
    name = ["ai.provider"],
    havingValue = "openai",
    matchIfMissing = true
)
class OpenAiService(
    @Qualifier("openAiRestClient")
    private val openAiRestClient: RestClient,
    @Value("\${openai.model}") private val model: String
): LlmProvider {

    private val logger = LoggerFactory.getLogger(OpenAiService::class.java)

    override fun generate(prompt: String): String {
        val request = OpenAiRequest(
            model = model,
            input = prompt
        )

        try {
            val response = openAiRestClient.post()
                .uri("/responses")
                .body(request)
                .retrieve()
                .body(OpenAiResponse::class.java)
                ?: throw AiProviderException("OpenAI returned an empty response")

            return response.extractText()
        } catch (exception: AiProviderException) {
            throw exception
        } catch (exception: Exception) {
            logger.error("OpenAI request failed", exception)
            throw AiProviderException("AI provider request failed", exception)
        }
    }
}