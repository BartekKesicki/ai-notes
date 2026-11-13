package com.sek.bar.ai_notes.data.remote.dto

import com.sek.bar.ai_notes.presentation.model.AiSummaryStatus
import kotlinx.serialization.Serializable

@Serializable
data class CreateNoteResponse(
    val id: Long,
    val latestAiSummary: AiSummaryJobDto? = null
)

@Serializable
data class AiSummaryJobDto(
    val summaryId: Long,
    val status: AiSummaryStatus
)