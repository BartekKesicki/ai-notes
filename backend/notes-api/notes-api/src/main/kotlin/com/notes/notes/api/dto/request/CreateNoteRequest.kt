package com.notes.notes.api.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateNoteRequest(

    @NotBlank
    @Size(min = 3, max = 100)
    val title: String,

    @NotBlank
    @Size(min = 3, max = 5000)
    val content: String,
)