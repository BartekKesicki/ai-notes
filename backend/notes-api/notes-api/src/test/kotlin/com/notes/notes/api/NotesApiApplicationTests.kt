
package com.notes.notes.api

import com.notes.notes.api.adapter.NotePersistenceAdapter
import com.notes.notes.api.exception.NoteNotFoundException
import com.notes.notes.api.model.Note
import com.notes.notes.api.repository.OutboxEventRepository
import com.notes.notes.api.service.AiSummaryService
import com.notes.notes.api.service.NoteServiceImpl
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import java.time.Instant
import kotlin.test.assertEquals

class NotesApiApplicationTests {

	private val userId = 10L

	@BeforeEach
	fun setUp() {
		val authentication = UsernamePasswordAuthenticationToken(
			userId,
			null,
			emptyList()
		)
		SecurityContextHolder.getContext().authentication = authentication
	}

	@AfterEach
	fun tearDown() {
		SecurityContextHolder.clearContext()
	}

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
			version = 1,
			userId = userId
		)

		every { adapter.findById(5, userId) } returns expectedNote

		val response = service.findById(5)

		assertEquals(5L, response.note?.id)
		verify { adapter.findById(5, userId) }
	}

	@Test
	fun `when get note by id then throw not found`() {
		val adapter = mockk<NotePersistenceAdapter>()
		val aiSummaryService = mockk<AiSummaryService>()
		val outboxEventRepository = mockk<OutboxEventRepository>()
		val service = NoteServiceImpl(adapter, aiSummaryService, outboxEventRepository)

		every { adapter.findById(5, userId) } returns null

		assertThrows<NoteNotFoundException> {
			service.findById(5)
		}

		verify { adapter.findById(5, userId) }
	}

	@Test
	fun `when delete note then call adapter`() {
		val adapter = mockk<NotePersistenceAdapter>()
		val aiSummaryService = mockk<AiSummaryService>()
		val outboxEventRepository = mockk<OutboxEventRepository>()
		val service = NoteServiceImpl(adapter, aiSummaryService, outboxEventRepository)

		every { adapter.delete(5, userId) } just runs

		service.delete(5)

		verify { adapter.delete(5, userId) }
	}
}
