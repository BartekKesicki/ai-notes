package com.notes.notes.api.repository

import com.notes.notes.api.ai_summary.OutboxEvent
import org.springframework.data.jpa.repository.JpaRepository

interface OutboxEventRepository : JpaRepository<OutboxEvent, Long> {
    fun findAllByPublishedFalse(): List<OutboxEvent>
}