package com.notes.notes.api.dto.response

import com.notes.notes.api.model.Note

data class GetAllNotesResponse(
    val notes: List<Note>,
)
