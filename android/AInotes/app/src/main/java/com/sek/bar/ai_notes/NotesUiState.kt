package com.sek.bar.ai_notes

data class NotesUiState(val notes: List<NoteDto> = emptyList(),
                        val isLoading: Boolean = false,
                        val error: ErrorCode? = null,
                        val isSaving: Boolean = false,
                        val saveError: ErrorCode? = null)
