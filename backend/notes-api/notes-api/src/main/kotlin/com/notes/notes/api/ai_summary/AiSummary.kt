package com.notes.notes.api.ai_summary

import com.notes.notes.api.entity.NoteEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "ai_summaries")
class AiSummary(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    val note: NoteEntity,

    @Enumerated(EnumType.STRING)
    val status: AiSummaryStatus,

    @Column(name = "ai_content")
    val aiContent: String? = null,

    @Column(name = "note_version", nullable = false)
    val noteVersion: Long,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant
)