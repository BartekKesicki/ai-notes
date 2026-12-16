
package com.notes.notes.api.service

import com.notes.notes.api.config.JwtProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.util.Base64

class JwtServiceTest {

    private val secret = Base64.getEncoder()
        .encodeToString(ByteArray(32) { 1 })

    private val jwtProperties = JwtProperties(
        secret = secret,
        accessTokenExpirationMs = 900_000
    )

    private val jwtService = JwtService(jwtProperties)

    @Test
    fun `when generating access token then return non empty token`() {
        // GIVEN
        val userId = 123L

        // WHEN
        val token = jwtService.generateAccessToken(userId)

        // THEN
        assertNotNull(token)
        assert(token.isNotBlank())
        assertEquals(3, token.split(".").size)
    }

    @Test
    fun `when extracting user id from valid token then return correct id`() {
        // GIVEN
        val userId = 123L
        val token = jwtService.generateAccessToken(userId)

        // WHEN
        val extractedUserId = jwtService.extractUserId(token)

        // THEN
        assertEquals(userId, extractedUserId)
    }

    @Test
    fun `when token signature is modified then reject token`() {
        // GIVEN
        val token = jwtService.generateAccessToken(123L)
        val parts = token.split(".")

        val modifiedToken = "${parts[0]}.${parts[1]}.invalid-signature"

        // WHEN / THEN
        assertThrows(Exception::class.java) {
            jwtService.extractUserId(modifiedToken)
        }
    }

    @Test
    fun `when token is expired then reject token`() {
        // GIVEN
        val expiredProperties = JwtProperties(
            secret = secret,
            accessTokenExpirationMs = 0
        )
        val expiredJwtService = JwtService(expiredProperties)

        val token = expiredJwtService.generateAccessToken(123L)

        // WHEN / THEN
        assertThrows(Exception::class.java) {
            expiredJwtService.extractUserId(token)
        }
    }
}
