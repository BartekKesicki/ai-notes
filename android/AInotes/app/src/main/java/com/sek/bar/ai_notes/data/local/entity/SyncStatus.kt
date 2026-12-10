package com.sek.bar.ai_notes.data.local.entity

enum class SyncStatus {
    PENDING,
    SYNCED,
    RETRYABLE_ERROR,
    PERMANENT_ERROR
}