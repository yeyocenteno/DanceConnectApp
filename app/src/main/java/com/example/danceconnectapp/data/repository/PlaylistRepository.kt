package com.example.danceconnectapp.data.repository

import android.util.Log
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.model.Playlist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response // <--- Asegúrate que esta línea esté aquí

/**
 * Repositorio para manejar la lógica de datos relacionada con las Playlists.
 */
class PlaylistRepository(
    private val prefs: UserPrefs // Aunque no se usa directamente aquí, se mantiene por consistencia
) {
    private val api = RetrofitClient.api

    /**
     * Busca playlists en Spotify a través del endpoint del backend.
     */
    suspend fun searchPlaylists(query: String): Result<List<Playlist>> {
        return withContext(Dispatchers.IO) {
            try {
                if (query.isBlank()) {
                    return@withContext Result.success(emptyList())
                }

                // 1. Llamar a la API
                // La variable 'response' es de tipo Response<PlaylistSearchResponse>
                val response = api.searchSpotifyPlaylist(query)

                // 2. Manejo de la respuesta HTTP
                if (response.isSuccessful && response.body() != null) {
                    val searchResponse = response.body()!!

                    // 3. Extraer la lista de Playlists
                    Log.d("PlaylistRepo", "Búsqueda exitosa. Resultados: ${searchResponse.playlists.size}")
                    // Los campos 'playlists' ahora se resuelven porque 'searchResponse' es un objeto PlaylistSearchResponse válido.
                    Result.success(searchResponse.playlists)
                } else {
                    // Manejo de errores
                    val errorMsg = response.errorBody()?.string() ?: "Error desconocido del servidor"
                    Log.e("PlaylistRepo", "Error en búsqueda: ${response.code()}. Mensaje: $errorMsg")
                    Result.failure(Exception("Error en la búsqueda de playlists: ${response.code()}"))
                }
            } catch (e: Exception) {
                // Manejo de errores de red o deserialización
                Log.e("PlaylistRepo", "Excepción de red/parseo: ${e.message}")
                Result.failure(e)
            }
        }
    }
}