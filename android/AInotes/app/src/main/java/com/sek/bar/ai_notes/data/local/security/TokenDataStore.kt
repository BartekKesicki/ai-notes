package com.sek.bar.ai_notes.data.local.security

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.tokenDataStore by preferencesDataStore(
    name = "secure_tokens"
)