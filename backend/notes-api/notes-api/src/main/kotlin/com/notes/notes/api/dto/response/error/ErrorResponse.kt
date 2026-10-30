package com.notes.notes.api.dto.response.error

data class ErrorResponse(
    val code: String,
    val message: String,
    val details: List<ErrorDetailRow> = emptyList()
)