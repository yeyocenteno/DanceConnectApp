package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.RetrofitClient

class AuthRepository(
    private val prefs: UserPrefs
) {
    private val api = RetrofitClient.api

    suspend fun loginWithGoogle(idToken: String): Result<Unit> {
        return try {
            val response = api.loginWithGoogle(idToken)

            if (response.isSuccessful) {

                val token = response.body()?.token  // Según cómo responde tu backend
                if (token != null) {
                    prefs.saveToken(token)
                }

                Result.success(Unit)
            } else {
                Result.failure(Exception("Error en el servidor: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun logout() {
        prefs.clear()
    }
}
