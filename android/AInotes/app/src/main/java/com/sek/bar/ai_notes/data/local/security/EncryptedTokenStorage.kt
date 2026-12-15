package com.sek.bar.ai_notes.data.local.security

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class EncryptedTokenStorage @Inject constructor(
    private val dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>,
    private val tokenCipher: TokenCipher
) : TokenStorage {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val ACCESS_TOKEN_IV = stringPreferencesKey("access_token_iv")

        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val REFRESH_TOKEN_IV = stringPreferencesKey("refresh_token_iv")
    }

    override suspend fun saveAccessToken(token: String) {
        val encryptedData = tokenCipher.encrypt(token)

        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = encryptedData.ciphertext
            preferences[ACCESS_TOKEN_IV] = encryptedData.iv
        }
    }

    override suspend fun getAccessToken(): String? {
        val preferences = dataStore.data.first()

        return decryptToken(
            ciphertext = preferences[ACCESS_TOKEN],
            iv = preferences[ACCESS_TOKEN_IV]
        )
    }

    override suspend fun saveRefreshToken(token: String) {
        val encryptedData = tokenCipher.encrypt(token)

        dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN] = encryptedData.ciphertext
            preferences[REFRESH_TOKEN_IV] = encryptedData.iv
        }
    }

    override suspend fun getRefreshToken(): String? {
        val preferences = dataStore.data.first()

        return decryptToken(
            ciphertext = preferences[REFRESH_TOKEN],
            iv = preferences[REFRESH_TOKEN_IV]
        )
    }

    override suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(ACCESS_TOKEN_IV)
            preferences.remove(REFRESH_TOKEN)
            preferences.remove(REFRESH_TOKEN_IV)
        }
    }

    private suspend fun decryptToken(
        ciphertext: String?,
        iv: String?
    ): String? {
        if (ciphertext == null && iv == null) {
            return null
        }

        if (ciphertext == null || iv == null) {
            clear()
            return null
        }

        return try {
            tokenCipher.decrypt(
                EncryptedData(
                    ciphertext = ciphertext,
                    iv = iv
                )
            )
        } catch (exception: java.security.GeneralSecurityException) {
            clear()
            null
        } catch (exception: IllegalArgumentException) {
            clear()
            null
        }
    }
}