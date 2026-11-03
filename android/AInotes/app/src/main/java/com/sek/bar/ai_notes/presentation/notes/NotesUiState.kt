package com.sek.bar.ai_notes.presentation.notes

import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.data.remote.dto.NoteDto

data class NotesUiState(val notes: List<NoteDto> = emptyList(),
                        val isLoading: Boolean = false,
                        val error: ErrorCode? = null,
                        val isSaving: Boolean = false,
                        val saveError: ErrorCode? = null)
