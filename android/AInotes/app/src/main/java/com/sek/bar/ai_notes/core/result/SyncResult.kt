package com.sek.bar.ai_notes.core.result

sealed class SyncResult {
    data object Success: SyncResult()
    data object PartialError: SyncResult()
    data object Error: SyncResult()
}