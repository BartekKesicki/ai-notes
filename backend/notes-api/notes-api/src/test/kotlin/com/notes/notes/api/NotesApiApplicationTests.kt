package com.notes.notes.api

import com.notes.notes.api.adapter.NotePersistenceAdapter
import com.notes.notes.api.exception.NoteNotFoundException
import com.notes.notes.api.model.Note
import com.notes.notes.api.repository.OutboxEventRepository
import com.notes.notes.api.service.AiSummaryService
import com.notes.notes.api.service.NoteServiceImpl
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.test.context.SpringBootTest
import java.time.Instant
import kotlin.test.assertEquals

@SpringBootTest
class NotesApiApplicationTests {

	@Test
	fun `when get note by id then return the note`() {
		val adapter = mockk<NotePersistenceAdapter>()
		val aiSummaryService = mockk<AiSummaryService>()
		val outboxEventRepository = mockk<OutboxEventRepository>()
		val service = NoteServiceImpl(adapter, aiSummaryService, outboxEventRepository)

		val expectedNote = Note(
			id = 5,
			title = "Test",
			content = "Hello",
			createdAt = Instant.now(),
			version = 1
		)

		every { adapter.findById(5) } returns expectedNote

		val response = service.findById(5)

        assertEquals( 5L, response.note?.id)
	}

	@Test
	fun `when get note by id then return null`() {
		val adapter = mockk<NotePersistenceAdapter>()
		val aiSummaryService = mockk<AiSummaryService>()
		val outboxEventRepository = mockk<OutboxEventRepository>()
		val service = NoteServiceImpl(adapter, aiSummaryService, outboxEventRepository)

		every { adapter.findById(5) } returns null

		assertThrows<NoteNotFoundException>{
			service.findById(5)
		}
	}

	@Test
	fun `when delete note then call adapter`() {
		val adapter = mockk<NotePersistenceAdapter>()
		val aiSummaryService = mockk<AiSummaryService>()
		val outboxEventRepository = mockk<OutboxEventRepository>()
		val service = NoteServiceImpl(adapter, aiSummaryService, outboxEventRepository)

		every { adapter.delete(5) } just Runs

		service.delete(5)

		verify { adapter.delete(5) }
	}

}
