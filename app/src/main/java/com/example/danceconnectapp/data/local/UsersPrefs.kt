package com.example.danceconnectapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

// Extensión para crear una única instancia de DataStore (Singleton pattern)
// El nombre "user_prefs" es como se llamará el archivo interno en el dispositivo
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPrefs(private val context: Context) {

    // Definición de las claves (Keys) para guardar los datos
    companion object {
        private val KEY_AUTH_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USERNAME = stringPreferencesKey("user_username")
        private val KEY_PROFILE_PIC_URL = stringPreferencesKey("user_profile_pic_url")
        private val KEY_IS_GUEST = booleanPreferencesKey("is_guest")
    }

    suspend fun setGuestMode(isGuest: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_GUEST] = isGuest
            if (isGuest) {
                preferences.remove(KEY_AUTH_TOKEN)
            }
        }
    }

    suspend fun isGuestMode(): Boolean {
        val preferences = context.dataStore.data.first()
        val hasToken = !preferences[KEY_AUTH_TOKEN].isNullOrBlank()
        return if (hasToken) false else (preferences[KEY_IS_GUEST] ?: false)
    }

    val isGuestFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            val hasToken = !preferences[KEY_AUTH_TOKEN].isNullOrBlank()
            if (hasToken) false else (preferences[KEY_IS_GUEST] ?: false)
        }

    // ----------------------------------------------------------------
    // GUARDAR DATOS (Escritura)
    // Todas las escrituras en DataStore deben ser funciones 'suspend'
    // ----------------------------------------------------------------

    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_AUTH_TOKEN] = token
            if (token.isNotBlank()) {
                preferences[KEY_IS_GUEST] = false
            }
        }
    }

    suspend fun saveUserId(userId: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_ID] = userId
        }
    }

    suspend fun saveUserEmail(email: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_EMAIL] = email
        }
    }

    // 🔥 FUNCIONES DE GUARDADO NUEVAS
    suspend fun saveUsername(username: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USERNAME] = username
        }
    }

    suspend fun saveProfilePictureUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PROFILE_PIC_URL] = url
        }
    }
    /**
     * Borra todos los datos (útil para Cerrar Sesión / Logout)
     */
    suspend fun clearAuthData() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    // ----------------------------------------------------------------
    // LEER DATOS (Lectura)
    // DataStore expone los datos como FLujos (Flows)
    // ----------------------------------------------------------------

    /**
     * Obtiene el token como un Flujo continuo.
     * Útil si quieres que la UI reaccione automáticamente si el token cambia.
     */
    val authTokenFlow: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[KEY_AUTH_TOKEN]
        }

    /**
     * Obtiene el token una sola vez (Síncrono dentro de una corrutina).
     * Útil para el Repository cuando necesitas el token YA para hacer una llamada a la API.
     */
    suspend fun getAuthToken(): String {
        // first() obtiene el primer valor disponible del flujo y cancela la recolección
        val preferences = context.dataStore.data.first()
        return preferences[KEY_AUTH_TOKEN] ?: ""
    }

    /**
     * Obtiene el ID del usuario una sola vez.
     */
    suspend fun getUserId(): String {
        val preferences = context.dataStore.data.first()
        return preferences[KEY_USER_ID] ?: ""
    }

    // 🔥 FUNCIONES DE LECTURA NUEVAS
    /**
     * Obtiene el username del usuario una sola vez.
     */
    suspend fun getUsername(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[KEY_USERNAME]
    }

    /**
     * Obtiene la URL de la foto de perfil una sola vez.
     */
    suspend fun getProfilePictureUrl(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[KEY_PROFILE_PIC_URL]
    }

    fun getTokenSync(): String {
        return runBlocking {
            // Bloqueamos el hilo momentáneamente para leer el DataStore
            context.dataStore.data.first()[KEY_AUTH_TOKEN] ?: ""
        }
    }
}