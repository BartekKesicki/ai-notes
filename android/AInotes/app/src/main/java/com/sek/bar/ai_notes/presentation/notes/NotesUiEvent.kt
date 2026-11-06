package com.sek.bar.ai_notes.presentation.notes

sealed interface NotesUiEvent {
    data class ShowSnackbar(val message: String) : NotesUiEvent
}