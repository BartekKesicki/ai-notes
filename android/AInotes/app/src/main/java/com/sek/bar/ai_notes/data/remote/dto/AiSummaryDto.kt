package com.sek.bar.ai_notes.data.remote.dto

data class AiSummaryDto(
    val summaryId: Long,
    val noteId: Long,
    val noteVersion: Int,
    val status: String,
    val aiContent: String?,
    val createdAt: String?
)