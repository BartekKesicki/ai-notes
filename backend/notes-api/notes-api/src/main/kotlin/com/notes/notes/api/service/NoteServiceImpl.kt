package com.notes.notes.api.service

import com.notes.notes.api.adapter.NotePersistenceAdapter
import com.notes.notes.api.dto.request.CreateNoteRequest
import com.notes.notes.api.dto.response.CreateNoteResponse
import com.notes.notes.api.dto.response.GetAllNotesResponse
import com.notes.notes.api.dto.response.GetNoteResponse
import com.notes.notes.api.exception.NoteNotFoundException
import com.notes.notes.api.model.Note
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDateTime

@Service
class NoteServiceImpl(
    val adapter: NotePersistenceAdapter,
    val aiSummaryService: AiSummaryService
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
        aiSummaryService.createPendingSummary(noteAdded, noteAdded.version)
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