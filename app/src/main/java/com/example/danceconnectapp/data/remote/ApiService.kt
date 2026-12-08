package com.example.danceconnectapp.data.remote

// IMPORTANTE: Importamos los modelos correctos desde data.model
import com.example.danceconnectapp.data.dto.UserSearchApiDto
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.model.FollowResponse
import com.example.danceconnectapp.data.model.GoogleLoginRequest
import com.example.danceconnectapp.data.model.LoginResponse
import com.example.danceconnectapp.data.model.PlaylistSearchResponse
import com.example.danceconnectapp.ui.screens.UserProfile
// import com.example.danceconnectapp.viewmodel.PlaylistViewModel // Nota: Evita usar ViewModels en la capa de API, usa un modelo de datos (Playlist)

import okhttp3.RequestBody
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

    // Esto representa el JSON que enviamos al backend:
    data class InitialSetupRequest(
        val username: String,
        val favoriteStyles: List<String>
    )

    // --- CLASSES ---
    // 🔥 Obtener una clase por ID (Nuevo)
    @GET("classes/{id}")
    suspend fun getClass(@Path("id") id: String): DanceClass

    // Obtener todas las clases
    @GET("classes")
    suspend fun getAllClasses(
        @Query("type") type: String? = null,
        @Query("free") free: Boolean? = null,
    ): List<DanceClass>

    // Crear/Guardar una nueva clase
    @POST("classes")
    suspend fun saveClass(@Body newClass: RequestBody): Response<DanceClass>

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


    // --- FAVORITES (Nuevas Rutas) ---
    // El backend espera: {"class_id": "uuid_de_la_clase"}
    // --- En ApiService.kt ---

    // El backend espera: {"class_id": "uuid_de_la_clase"}
    data class FavoriteRequest(val class_id: String) // Aún la usamos para POST


    @POST("usuarios/me/favorites")
    suspend fun addFavorite(@Body request: FavoriteRequest): Response<Unit>

    @DELETE("usuarios/me/favorites")
    suspend fun removeFavorite(@Query("class_id") classId: String): Response<Unit>

    // 🔥 Obtener perfil público (puede ser el mío o de otro)
    @GET("usuarios/{id}")
    suspend fun getUserProfile(@Path("id") userId: String): Response<UserProfile>

    // 🔥 Seguir
    @POST("usuarios/{id}/follow")
    suspend fun followUser(@Path("id") userId: String): Response<Unit>

    // 🔥 Dejar de Seguir
    @DELETE("usuarios/{id}/follow")
    suspend fun unfollowUser(@Path("id") userId: String): Response<Unit>

/*    @POST("/users/{userId}/follow")
    suspend fun toggleFollowUser(
        @Path("userId") userId: String
    ): Response<FollowResponse>*/

    // Dentro de la interfaz ApiService { ... }

    @GET("usuarios/search") // 🚨 Ajusta esta ruta si es diferente en tu API
    suspend fun searchUsersByUsername(
        @Query("query") query: String
    ): List<UserSearchApiDto>

    // 🔥 NUEVO: Ruta para completar la configuración inicial del usuario
    @PUT("usuarios/setup-initial")
    suspend fun completeInitialSetup(@Body request: InitialSetupRequest): Response<Unit>

    // --- HEALTH CHECK ---
    @GET("health")
    suspend fun health(): Map<String, String>
}
