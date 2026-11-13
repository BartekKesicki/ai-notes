package com.sek.bar.ai_notes.data.remote.dto

import com.sek.bar.ai_notes.presentation.model.AiSummaryStatus

data class AiSummaryDto(
    val summaryId: Long,
    val noteId: Long,
    val noteVersion: Int,
    val status: AiSummaryStatus,
    val aiContent: String?,
    val createdAt: String?
)