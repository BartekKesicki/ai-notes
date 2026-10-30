package com.notes.notes.api.exception

import com.notes.notes.api.dto.response.error.ErrorCode
import com.notes.notes.api.dto.response.error.ErrorMessage

class NoteNotFoundException(
    val noteId: Long
) : BaseApplicationException(
    ErrorCode.NOTE_NOT_FOUND,
    ErrorMessage.NOTE_NOT_FOUND
)