package com.sek.bar.ai_notes.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateNoteResponse(
    val id: Long
)