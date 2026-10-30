package com.notes.notes.api.service

import com.notes.notes.api.dto.request.CreateNoteRequest
import com.notes.notes.api.dto.response.CreateNoteResponse
import com.notes.notes.api.dto.response.GetAllNotesResponse
import com.notes.notes.api.dto.response.GetNoteResponse

interface NoteService {

    fun save(noteRequest: CreateNoteRequest): CreateNoteResponse

    fun delete(id: Long)

    fun findById(id: Long): GetNoteResponse

    fun getAll(): GetAllNotesResponse
}