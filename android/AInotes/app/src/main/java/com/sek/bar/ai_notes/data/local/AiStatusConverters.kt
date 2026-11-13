package com.sek.bar.ai_notes.data.local

import androidx.room.TypeConverter
import com.sek.bar.ai_notes.presentation.model.AiSummaryStatus

class AiSummaryConverters {

    @TypeConverter
    fun fromStatus(status: AiSummaryStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStatus(value: String): AiSummaryStatus {
        return AiSummaryStatus.valueOf(value)
    }
}