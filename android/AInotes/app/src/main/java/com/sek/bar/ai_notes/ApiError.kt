package com.sek.bar.ai_notes

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val code: String? = null,
    val message: String? = null
)