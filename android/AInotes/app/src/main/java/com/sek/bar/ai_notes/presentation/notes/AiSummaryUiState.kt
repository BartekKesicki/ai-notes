package com.sek.bar.ai_notes.presentation.notes

sealed interface AiSummaryUiState {
    data object Pending: AiSummaryUiState
    data object Processing: AiSummaryUiState
    data class Completed(val text: String): AiSummaryUiState
    data class Failed(val message: String): AiSummaryUiState
    data object TimeOut: AiSummaryUiState
    data object Idle: AiSummaryUiState
}