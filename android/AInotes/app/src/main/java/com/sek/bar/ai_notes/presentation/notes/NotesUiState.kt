package com.sek.bar.ai_notes.presentation.notes

import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.data.local.entity.NoteEntity

data class NotesUiState(val notes: List<NoteEntity> = emptyList(),
                        val isLoading: Boolean = false,
                        val error: ErrorCode? = null,
                        val isSaving: Boolean = false,
                        val saveError: ErrorCode? = null,
                        val saveMessage: String? = null,
                        val isRefreshing: Boolean = false,
                        val refreshError: ErrorCode? = null)
