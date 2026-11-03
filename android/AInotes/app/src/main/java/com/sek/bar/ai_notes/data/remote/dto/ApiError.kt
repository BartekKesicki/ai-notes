package com.sek.bar.ai_notes.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val code: String? = null,
    val message: String? = null
)