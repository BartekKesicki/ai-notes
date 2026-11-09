package com.sek.bar.ai_notes.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sek.bar.ai_notes.data.local.entity.AiSummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiSummaryDao {

    @Query("SELECT * FROM ai_summaries ORDER BY summaryId DESC")
    fun getAllSummaries(): Flow<List<AiSummaryEntity>>

    @Upsert
    suspend fun insertAiSummary(aiSummary: AiSummaryEntity)

    @Query("""
    SELECT * FROM ai_summaries
    WHERE note_local_id = :noteLocalId
    ORDER BY summaryId DESC
""")
    fun getSummariesForNote(noteLocalId: Long): Flow<List<AiSummaryEntity>>
}