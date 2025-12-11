package com.example.danceconnectapp.data.repository

import android.util.Base64
import android.util.Log
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.ui.screens.UserProfile
import org.json.JSONObject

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

    suspend fun addFavorite(classId: String): Result<Unit> {
        return try {
            val response = api.addFavorite(ApiService.FavoriteRequest(class_id = classId))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al añadir favorito: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(classId: String): Result<Unit> {
        return try {
            val response = api.removeFavorite(classId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar favorito: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentPublisherData(): Map<String, String?> {
        // Asumo que tienes métodos para obtener el username y la picture URL
        // Si no los tienes, agrégalos a UserPrefs y llámalos aquí.
        val username = prefs.getUsername() // DEBES IMPLEMENTAR ESTE MÉTODO EN UserPrefs
        val imageUrl = prefs.getProfilePictureUrl() // DEBES IMPLEMENTAR ESTE MÉTODO EN UserPrefs

        // Retornar un mapa con los datos
        return mapOf(
            "publisherId" to prefs.getUserId(), // Asumo que tienes prefs.getUserId()
            "publisherUsername" to username,
            "publisherImageUrl" to imageUrl
        )
    }

    suspend fun getCurrentUserId(): String? {
        return prefs.getAuthToken() //  el ID del usuario si lo guardas por separado
        // Si solo guardas el token, es mejor obtener el ID de las preferencias de usuario si lo tienes.
        // Si el ID se extrae del token JWT, esa lógica debería estar en ProfileRepository o AuthRepository.
    }


    suspend fun getCurrentUser(): String? {
        // Asumimos que prefs.getAuthToken() devuelve el token JWT largo
        val jwtToken = prefs.getAuthToken()

        if (jwtToken.isNullOrEmpty()) {
            return null
        }

        return try {
            // Un JWT está compuesto por 3 partes: Header.Payload.Signature
            val parts = jwtToken.split(".")
            if (parts.size != 3) {
                Log.e("JWT_EXTRACT", "Token mal formado: $jwtToken")
                return null
            }

            // 1. Obtener el Payload (segunda parte)
            val payload = parts[1]

            // 2. Decodificar el Payload de Base64 (usando el formato URL_SAFE)
            // Se usa Base64.NO_WRAP para evitar saltos de línea si el token es muy largo.
            val decodedBytes = Base64.decode(
                payload,
                Base64.URL_SAFE or Base64.NO_WRAP
            )
            val decodedString = String(decodedBytes)

            // 3. Parsear el JSON para extraer el claim 'sub' (Subject = User ID)
            val jsonObject = JSONObject(decodedString)
            val userId = jsonObject.optString("sub")

            // 4. Devolver el ID si no está vacío
            if (userId.isNotEmpty()) {
                userId
            } else {
                Log.e("JWT_EXTRACT", "Claim 'sub' no encontrado o vacío en el token.")
                null
            }

        } catch (e: Exception) {
            Log.e("JWT_EXTRACT", "Error al decodificar o parsear el token: ${e.message}")
            null
        }
    }

    // Obtener perfil por ID (si userId es null, obtenemos "me")
    suspend fun getProfileById(userId: String?): Result<UserProfile> {
        return try {
            if (userId == null) {
                // Si es null, usamos la ruta vieja /me (o podrías mapearlo en el backend)
                Result.success(api.getProfile())
            } else {
                val response = api.getUserProfile(userId)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun followUser(userId: String): Result<Unit> {
        return try {
            val response = api.followUser(userId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error al seguir"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun unfollowUser(userId: String): Result<Unit> {
        return try {
            val response = api.unfollowUser(userId)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error al dejar de seguir"))
        } catch (e: Exception) { Result.failure(e) }
    }
}
