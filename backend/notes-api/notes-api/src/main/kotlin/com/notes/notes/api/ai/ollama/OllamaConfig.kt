package com.notes.notes.api.ai.ollama

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.client.RestClient

@Configuration
class OllamaConfig {

    @Bean
    fun ollamaRestClient(
        @Value("\${ollama.base-url}") baseUrl: String
    ): RestClient {
        return RestClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader(
                HttpHeaders.CONTENT_TYPE,
                MediaType.APPLICATION_JSON_VALUE
            )
            .build()
    }
}