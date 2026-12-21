package com.notes.notes.api.ai

import com.notes.notes.api.ai.openai.OpenAiService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/ai")
class AiController(
    private val openAiService: OpenAiService
) {

    @PostMapping("/generate")
    fun generate(@RequestBody request: GenerateRequest): GenerateResponse {
        val result = openAiService.generate(request.prompt)
        return GenerateResponse(result)
    }
}

data class GenerateRequest(
    val prompt: String
)

data class GenerateResponse(
    val response: String
)