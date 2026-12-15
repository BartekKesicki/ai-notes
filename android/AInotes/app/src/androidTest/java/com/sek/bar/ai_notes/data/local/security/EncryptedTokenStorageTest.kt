package com.sek.bar.ai_notes.data.local.security

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EncryptedTokenStorageTest {

    private lateinit var storage: EncryptedTokenStorage
    private lateinit var dataStore: androidx.datastore.core.DataStore<
            androidx.datastore.preferences.core.Preferences
            >

    @Before
    fun setUp() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val keyStoreManager = AndroidKeyStoreManager()
        val cipher = AesGcmTokenCipher(keyStoreManager)

        dataStore = context.tokenDataStore
        storage = EncryptedTokenStorage(dataStore, cipher)
    }

    @After
    fun tearDown() = runTest {
        storage.clear()
    }

    @Test
    fun saveAndGetAccessToken_returnsOriginalToken() = runTest {
        val token = "test-access-token"

        storage.saveAccessToken(token)

        assertEquals(token, storage.getAccessToken())
    }

    @Test
    fun saveAndGetRefreshToken_returnsOriginalToken() = runTest {
        val token = "test-refresh-token"

        storage.saveRefreshToken(token)

        assertEquals(token, storage.getRefreshToken())
    }

    @Test
    fun clear_removesBothTokens() = runTest {
        storage.saveAccessToken("access-token")
        storage.saveRefreshToken("refresh-token")

        storage.clear()

        assertNull(storage.getAccessToken())
        assertNull(storage.getRefreshToken())
    }

    @Test
    fun saveAccessToken_storesEncryptedValue() = runTest {
        // Given
        val token = "my-secret-access-token"

        // When
        storage.saveAccessToken(token)

        // Then
        val preferences = dataStore.data.first()

        val storedCiphertext = preferences[stringPreferencesKey("access_token")]
        val storedIv = preferences[stringPreferencesKey("access_token_iv")]

        assertNotNull(storedCiphertext)
        assertNotNull(storedIv)
        assertNotEquals(token, storedCiphertext)
    }
}