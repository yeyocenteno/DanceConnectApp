package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.remote.ApiService.FavoriteRequest

// No necesitamos UserPrefs en este caso si el token ya está en RetrofitClient
// Pero lo dejamos si lo necesitaras para el futuro
class FavoritesRepository() {

    private val api = RetrofitClient.api

    // Función para añadir un favorito en el backend
    suspend fun addFavorite(classId: String): Result<Unit> {
        return try {
            val response = api.addFavorite(FavoriteRequest(class_id = classId))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                // El backend devuelve 400 si ya existe, lo tratamos como éxito
                if (response.code() == 400) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Error al añadir favorito: ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Función para eliminar un favorito en el backend
    suspend fun removeFavorite(classId: String): Result<Unit> {
        return try {
            val response = api.removeFavorite(classId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                // El backend devuelve 400 si no existe, lo tratamos como éxito
                if (response.code() == 400) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Error al eliminar favorito: ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}