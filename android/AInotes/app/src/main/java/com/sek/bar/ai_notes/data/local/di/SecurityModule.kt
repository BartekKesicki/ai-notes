package com.sek.bar.ai_notes.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.sek.bar.ai_notes.data.local.security.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideTokenDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return context.tokenDataStore
    }

    @Provides
    @Singleton
    fun provideAndroidKeyStoreManager(): AndroidKeyStoreManager {
        return AndroidKeyStoreManager()
    }

    @Provides
    @Singleton
    fun provideTokenCipher(
        keyStoreManager: AndroidKeyStoreManager
    ): TokenCipher {
        return AesGcmTokenCipher(keyStoreManager)
    }

    @Provides
    @Singleton
    fun provideTokenStorage(
        dataStore: DataStore<Preferences>,
        tokenCipher: TokenCipher
    ): TokenStorage {
        return EncryptedTokenStorage(dataStore, tokenCipher)
    }
}