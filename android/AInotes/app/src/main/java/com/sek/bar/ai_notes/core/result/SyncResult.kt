package com.sek.bar.ai_notes.core.result

sealed interface SyncResult {

    data class Completed(
        val syncedCount: Int
    ) : SyncResult

    data class CompletedWithErrors(
        val syncedCount: Int,
        val transientErrorCount: Int,
        val permanentErrorCount: Int
    ) : SyncResult

    data object AuthError : SyncResult

    data object UnexpectedError : SyncResult
}