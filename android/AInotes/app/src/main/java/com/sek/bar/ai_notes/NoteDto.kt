package com.sek.bar.ai_notes

import kotlinx.serialization.Serializable

@Serializable
data class NoteDto(
    val id: Long?,
    val title: String,
    val content: String
)