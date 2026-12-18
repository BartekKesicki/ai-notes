package com.notes.notes.api

import com.notes.notes.api.adapter.NotePersistenceAdapter
import com.notes.notes.api.entity.NoteEntity
import com.notes.notes.api.repository.NoteJpaRepository
import jakarta.persistence.EntityManager
import com.notes.notes.api.entity.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.springframework.boot.testcontainers.service.connection.ServiceConnection

@Testcontainers
@SpringBootTest
@Transactional
class NotePersistenceAdapterIntegrationTest {

    @Autowired
    lateinit var adapter: NotePersistenceAdapter

    @Autowired
    lateinit var repository: NoteJpaRepository

    @Autowired
    lateinit var entityManager: EntityManager

    @Test
    fun `when delete note then set deletedAt`() {
        // GIVEN
        val user = createTestUser()

        val note = repository.save(
            NoteEntity(
                title = "Integration test title",
                content = "Integration test content",
                createdAt = Instant.now(),
                user = user
            )
        )

        // WHEN
        adapter.delete(note.id!!, user.id!!)

        entityManager.flush()
        entityManager.clear()

        // THEN
        val deletedNote = repository.findById(note.id!!)
        assertNotNull(deletedNote.get().deletedAt)
    }

    @Test
    fun `when note is soft deleted then return null`() {
        // GIVEN
        val user = createTestUser()

        val note = repository.save(
            NoteEntity(
                title = "Integration test title",
                content = "Integration test content",
                createdAt = Instant.now(),
                deletedAt = Instant.now(),
                user = user
            )
        )

        // WHEN
        val expectedNote = adapter.findById(
            note.id!!,
            user.id!!
        )

        // THEN
        assertNull(expectedNote)
    }

    private fun createTestUser(): User {
        val user = User(
            email = "test-${System.nanoTime()}@example.com",
            passwordHash = "test-hash"
        )

        entityManager.persist(user)
        entityManager.flush()

        return user
    }


    @Test
    fun `user can only access own notes`() {
        // GIVEN
        val userA = createTestUser()
        val userB = createTestUser()

        val noteA = repository.save(
            NoteEntity(
                title = "User A note",
                content = "Private content A",
                createdAt = Instant.now(),
                user = userA
            )
        )

        val noteB = repository.save(
            NoteEntity(
                title = "User B note",
                content = "Private content B",
                createdAt = Instant.now(),
                user = userB
            )
        )

        entityManager.flush()
        entityManager.clear()

        // WHEN
        val notesForUserA = adapter.getAll(userA.id!!)
        val foreignNote = adapter.findById(noteB.id!!, userA.id!!)

        adapter.delete(noteB.id!!, userA.id!!)

        entityManager.flush()
        entityManager.clear()

        // THEN
        assertEquals(1, notesForUserA.size)
        assertEquals(noteA.id, notesForUserA.first().id)
        assertNull(foreignNote)

        val noteBFromDatabase = repository.findById(noteB.id!!).get()
        assertNull(noteBFromDatabase.deletedAt)
    }


    companion object {

        @Container
        @ServiceConnection
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16")
    }
}