package com.notes.notes.api.service

import com.notes.notes.api.ai_summary.AiSummary
import com.notes.notes.api.ai_summary.AiSummaryStatus
import com.notes.notes.api.mapper.toEntity
import com.notes.notes.api.model.Note
import com.notes.notes.api.repository.AiSummaryRepository
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class AiSummaryServiceImpl(
    private val aiSummaryRepository: AiSummaryRepository
): AiSummaryService {
    override fun createPendingSummary(
        note: Note,
        noteVersion: Long
    ): AiSummary {
        val summary = AiSummary(
            note = note.toEntity(),
            status = AiSummaryStatus.PENDING,
            aiContent = null,
            noteVersion = noteVersion,
            createdAt = Instant.now()
        )

        return aiSummaryRepository.save(summary)
    }
}