package com.notes.notes.api.service

import com.notes.notes.api.adapter.NotePersistenceAdapter
import com.notes.notes.api.ai_summary.OutboxEvent
import com.notes.notes.api.dto.request.CreateNoteRequest
import com.notes.notes.api.dto.response.CreateNoteResponse
import com.notes.notes.api.dto.response.GetAllNotesResponse
import com.notes.notes.api.dto.response.GetNoteResponse
import com.notes.notes.api.exception.NoteNotFoundException
import com.notes.notes.api.model.Note
import com.notes.notes.api.repository.OutboxEventRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDateTime

@Service
class NoteServiceImpl(
    private val adapter: NotePersistenceAdapter,
    private val aiSummaryService: AiSummaryService,
    private val outboxEventRepository: OutboxEventRepository
): NoteService {


    @Transactional
    override fun save(noteRequest: CreateNoteRequest): CreateNoteResponse {
        val note = Note(
            title = noteRequest.title,
            content = noteRequest.content,
            createdAt = Instant.now(),
            version = 1
        )
        val noteAdded = adapter.save(note)
        val summary = aiSummaryService.createPendingSummary(noteAdded, noteAdded.version)

        val summaryId = summary.id
            ?: throw IllegalStateException("AiSummary ID is null")

        val event = OutboxEvent(
            eventType = "AI_SUMMARY_REQUESTED",
            aggregateId = summaryId,
            payload = """{"summaryId": ${summaryId}}""",
            createdAt = Instant.now()
        )

        outboxEventRepository.save(event)
        return CreateNoteResponse(
            id = noteAdded.id ?: throw IllegalStateException(),
        )
    }

    override fun delete(id: Long) {
        adapter.delete(id)
    }

    override fun findById(id: Long): GetNoteResponse {
        val note = adapter.findById(id)
            ?: throw NoteNotFoundException(noteId = id)
        return GetNoteResponse(
            note = note,
        )
    }

    override fun getAll(): GetAllNotesResponse {
        val notes = adapter.getAll()
        return GetAllNotesResponse(
            notes = notes,
        )
    }

}