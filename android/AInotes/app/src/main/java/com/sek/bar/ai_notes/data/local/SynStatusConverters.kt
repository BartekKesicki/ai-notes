package com.sek.bar.ai_notes.data.local

import androidx.room.TypeConverter
import com.sek.bar.ai_notes.data.local.entity.SyncStatus

class SyncStatusConverter {

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String {
        return status.name
    }

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus {
        return SyncStatus.valueOf(value)
    }
}