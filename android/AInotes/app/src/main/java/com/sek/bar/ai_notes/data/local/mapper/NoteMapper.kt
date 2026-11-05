package com.sek.bar.ai_notes.data.local.mapper

import com.sek.bar.ai_notes.data.local.entity.NoteEntity
import com.sek.bar.ai_notes.data.remote.dto.NoteDto

fun NoteDto.toEntity(): NoteEntity {
    return NoteEntity(
        serverId = id,
        title = title,
        content = content
    )
}