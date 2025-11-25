package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.ui.screens.DanceClass
import com.example.danceconnectapp.ui.screens.UserProfile

class ProfileRepository(
    private val prefs: UserPrefs
) {
    private val api = RetrofitClient.api


    // 1. 🔥 FUNCIÓN PARA OBTENER SÓLO LA INFO BÁSICA DEL PERFIL
    // (Llama a /usuarios/me)
    suspend fun getBaseProfile(): Result<UserProfile> {
        return try {
            Result.success(api.getProfile())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 2. 🔥 FUNCIÓN PARA OBTENER LAS CLASES PUBLICADAS
    // (Llama a /classes/me)
    suspend fun getPublishedClasses(): Result<List<DanceClass>> {
        return try {
            // Nota: Aquí estamos llamando directamente al nuevo método en ApiService
            Result.success(api.getMyClasses())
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
