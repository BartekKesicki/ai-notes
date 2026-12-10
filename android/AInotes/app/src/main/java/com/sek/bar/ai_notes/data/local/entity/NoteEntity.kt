package com.sek.bar.ai_notes.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notes",
    indices = [Index(value = ["serverId"], unique = true)]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val serverId: Long? = null,
    val title: String,
    val content: String,
    val syncStatus: SyncStatus = SyncStatus.PENDING
)