package com.notes.notes.api.ai

import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/ai")
class AiController(
    private val aiService: AiService
) {

    @PostMapping("/generate")
    fun generate(@RequestBody request: GenerateRequest): GenerateResponse {
        val result = aiService.generate(request.prompt)
        return GenerateResponse(result)
    }
}

data class GenerateRequest(
    val prompt: String
)

data class GenerateResponse(
    val response: String
)