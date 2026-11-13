package com.sek.bar.ai_notes.data.repository

import com.sek.bar.ai_notes.data.local.dao.AiSummaryDao
import com.sek.bar.ai_notes.data.local.entity.AiSummaryEntity
import com.sek.bar.ai_notes.data.local.mapper.toEntity
import com.sek.bar.ai_notes.data.remote.api.NotesApi
import com.sek.bar.ai_notes.presentation.model.AiSummaryStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration.Companion.milliseconds

class AiSummaryRepository(
    private val api: NotesApi,
    private val aiSummaryDao: AiSummaryDao
) {

    fun getSummariesForNote(noteLocalId: Long): Flow<List<AiSummaryEntity>> {
        return aiSummaryDao.getSummariesForNote(noteLocalId)
    }

    suspend fun saveSummary(summary: AiSummaryEntity) {
        aiSummaryDao.insertAiSummary(summary)
    }

    suspend fun refreshSummary(
        summaryId: Long,
        noteLocalId: Long
    ) {
        val dto = api.getAiSummary(summaryId)
        aiSummaryDao.insertAiSummary(dto.toEntity(noteLocalId))
    }

    suspend fun pollSummary(
        summaryId: Long,
        noteLocalId: Long
    ) {
        var attempts = 0
        val maxAttempts = 20

        while (attempts < maxAttempts) {

            try {
                val dto = api.getAiSummary(summaryId)

                aiSummaryDao.insertAiSummary(dto.toEntity(noteLocalId))

                when (dto.status) {
                    AiSummaryStatus.PENDING,
                    AiSummaryStatus.PROCESSING -> {
                        attempts++
                        delay(3000.milliseconds)
                    }
                    AiSummaryStatus.COMPLETED,
                    AiSummaryStatus.FAILED -> return
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }
}