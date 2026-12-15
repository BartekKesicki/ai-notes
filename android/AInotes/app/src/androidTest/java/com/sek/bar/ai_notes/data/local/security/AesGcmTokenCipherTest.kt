package com.sek.bar.ai_notes.data.local.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AesGcmTokenCipherTest {

    @Test
    fun encryptAndDecrypt_returnsOriginalText() {
        val keyStoreManager = AndroidKeyStoreManager()
        val cipher = AesGcmTokenCipher(keyStoreManager)

        val originalToken = "test-access-token-123"

        val encryptedData = cipher.encrypt(originalToken)
        val decryptedToken = cipher.decrypt(encryptedData)

        assertEquals(originalToken, decryptedToken)
        assertNotEquals(originalToken, encryptedData.ciphertext)
        assertNotNull(encryptedData.iv)
    }

    @Test
    fun encryptingSameTextTwice_producesDifferentCiphertext() {
        val keyStoreManager = AndroidKeyStoreManager()
        val cipher = AesGcmTokenCipher(keyStoreManager)

        val token = "test-access-token-123"

        val first = cipher.encrypt(token)
        val second = cipher.encrypt(token)

        assertNotEquals(first.iv, second.iv)
        assertNotEquals(first.ciphertext, second.ciphertext)
    }
}