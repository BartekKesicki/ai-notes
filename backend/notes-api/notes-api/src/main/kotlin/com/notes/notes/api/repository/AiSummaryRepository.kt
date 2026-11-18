package com.notes.notes.api.repository

import com.notes.notes.api.ai_summary.AiSummary
import com.notes.notes.api.ai_summary.AiSummaryStatus
import org.springframework.data.jpa.repository.JpaRepository

interface AiSummaryRepository: JpaRepository<AiSummary, Long> {
    fun findAllByNoteId(noteId: Long): List<AiSummary>
    fun findAllByStatus(status: AiSummaryStatus): List<AiSummary>
}