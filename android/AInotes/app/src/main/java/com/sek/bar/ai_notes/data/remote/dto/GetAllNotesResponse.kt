package com.sek.bar.ai_notes.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class GetAllNotesResponse(
    val notes: List<NoteDto>
)