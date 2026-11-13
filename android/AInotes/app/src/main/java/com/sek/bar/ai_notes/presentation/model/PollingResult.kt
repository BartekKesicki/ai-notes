package com.sek.bar.ai_notes.presentation.model

sealed interface PollingResult {
    data class Completed(val text: String) : PollingResult
    data class Failed(val message: String) : PollingResult
    data object TimedOut : PollingResult
}