package com.example.danceconnectapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

// --- ESTA LÍNEA ES CRÍTICA (extensión del Context) ---
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("user_prefs")

class UserPrefs(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("token")
    }

    // Save Token
    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    // Get Token (suspend)
    suspend fun getToken(): String? {
        val prefs = context.dataStore.data.first()
        return prefs[TOKEN_KEY]
    }

    // Get Token Sync (for Interceptor)
    fun getTokenSync(): String? = runBlocking {
        getToken()
    }

    // Clear all prefs
    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
