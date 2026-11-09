package com.sek.bar.ai_notes.data.repository

import com.sek.bar.ai_notes.data.local.dao.AiSummaryDao
import com.sek.bar.ai_notes.data.local.entity.AiSummaryEntity
import com.sek.bar.ai_notes.data.local.mapper.toEntity
import com.sek.bar.ai_notes.data.remote.api.NotesApi
import kotlinx.coroutines.flow.Flow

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
}