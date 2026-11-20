package com.notes.notes.api.service

import com.notes.notes.api.ai_summary.AiSummary
import com.notes.notes.api.model.Note

interface AiSummaryService {
    fun createPendingSummary(
        note: Note,
        noteVersion: Long
    ): AiSummary
}