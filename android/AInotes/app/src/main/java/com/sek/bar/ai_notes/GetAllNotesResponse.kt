package com.sek.bar.ai_notes

import kotlinx.serialization.Serializable

@Serializable
data class GetAllNotesResponse(
    val notes: List<NoteDto>
)