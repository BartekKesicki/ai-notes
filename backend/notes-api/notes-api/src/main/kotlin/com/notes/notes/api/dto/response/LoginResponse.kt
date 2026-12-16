package com.notes.notes.api.dto.response

data class LoginResponse(
    val id: Long,
    val email: String,
    val accessToken: String,
    val tokenType: String = "Bearer"
)