package com.example.danceconnectapp.data.remote

// IMPORTANTE: Importamos los modelos correctos desde data.model
import com.example.danceconnectapp.data.model.GoogleLoginRequest
import com.example.danceconnectapp.data.model.LoginResponse
import com.example.danceconnectapp.data.model.PlaylistSearchResponse
import com.example.danceconnectapp.ui.screens.DanceClass
import com.example.danceconnectapp.ui.screens.UserProfile
// import com.example.danceconnectapp.viewmodel.PlaylistViewModel // Nota: Evita usar ViewModels en la capa de API, usa un modelo de datos (Playlist)

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// NOTA: La BASE_URL se configura en RetrofitClient, no es necesario tenerla aquí,
// pero si la usas de referencia está bien.

interface ApiService {

    // --- AUTH ---
    // Ahora usa el LoginResponse de 'data.model' que tiene accessToken, userId, etc.
    @POST("auth/google-login")
    suspend fun loginWithGoogle(@Body request: GoogleLoginRequest): Response<LoginResponse>

    // --- CLASSES ---
    // 🔥 Obtener una clase por ID (Nuevo)
    @GET("classes/{id}")
    suspend fun getClass(@Path("id") id: String): DanceClass

    // Obtener todas las clases
    @GET("classes")
    suspend fun getAllClasses(): List<DanceClass>

    // Crear/Guardar una nueva clase
    @POST("classes")
    suspend fun saveClass(@Body newClass: DanceClass)

    @POST("clases")
    suspend fun createClass(@Body classData: DanceClass): Response<DanceClass>

    // Borrar una clase
    @DELETE("classes/{id}")
    suspend fun deleteClass(@Path("id") id: String)

    // --- PROFILE ---
    @GET("usuarios/me")
    suspend fun getProfile(): UserProfile

    @PUT("usuarios/me")
    suspend fun updateProfile(@Body profile: UserProfile)

    // 🔥 NUEVO: Obtener las clases publicadas por el usuario logueado
    @GET("classes/me")
    suspend fun getMyClasses(): List<DanceClass> // <-- Usamos DanceClass

    // --- SPOTIFY SEARCH ---
    // Nota: Asegúrate de crear una data class 'PlaylistSearchResponse' en tus modelos
    // para no tener errores aquí. Por ahora lo dejo comentado si no existe.
    // --- SPOTIFY SEARCH ---
    @GET("playlists/search")
    suspend fun searchSpotifyPlaylist(
        @Query("q") query: String
    ): Response<PlaylistSearchResponse> // <--- ¡CORREGIDO!


    // --- HEALTH CHECK ---
    @GET("health")
    suspend fun health(): Map<String, String>
}