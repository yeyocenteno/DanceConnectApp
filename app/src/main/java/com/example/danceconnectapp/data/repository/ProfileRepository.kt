package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.ui.screens.UserProfile

class ProfileRepository(
    private val prefs: UserPrefs
) {
    private val api = RetrofitClient.api


    suspend fun getProfile(): Result<UserProfile> {
        return try {
            Result.success(api.getProfile())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(profile: UserProfile): Result<Unit> {
        return try {
            api.updateProfile(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 🔥 NUEVA FUNCIÓN: Cerrar Sesión
    suspend fun logout(): Result<Unit> {
        return try {
            prefs.clearAuthData() // <--- Llama a DataStore para borrar el token
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
