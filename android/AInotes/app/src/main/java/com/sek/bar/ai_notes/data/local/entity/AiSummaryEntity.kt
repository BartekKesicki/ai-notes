package com.sek.bar.ai_notes.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ai_summaries",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["localId"],
            childColumns = ["noteLocalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("noteLocalId")]
)
data class AiSummaryEntity(
    @PrimaryKey
    val summaryId: Long,

    @ColumnInfo(name = "note_local_id")
    val noteLocalId: Long,

    @ColumnInfo(name = "ai_content")
    val aiContent: String? = null,

    val status: String,

    @ColumnInfo(name = "note_version")
    val noteVersion: Int,

    val createdAt: String? = null
)