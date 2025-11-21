package com.example.danceconnectapp.data.remote

import com.example.danceconnectapp.ui.screens.DanceClass
import com.example.danceconnectapp.ui.screens.UserProfile
import com.example.danceconnectapp.viewmodel.PlaylistViewModel
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.Response


const val BASE_URL = "http://TU_IP_O_DOMINIO:5000/"

data class LoginRequest(val id_token: String)

data class LoginResponse(
    val token: String,
    val user: UserProfile
)

data class PlaylistSearchResponse(
    val playlists: List<PlaylistViewModel>
)

interface ApiService {

    // --- AUTH ---
    @POST("auth/google")
    suspend fun loginWithGoogle(
        @Query("id_token") idToken: String
    ): Response<AuthResponse>

    data class AuthResponse(val token: String)



    // --- CLASSES (tabla JSON en Flask) ---
    @GET("classes")
    suspend fun getAllClasses(): List<DanceClass>

    @POST("classes")
    suspend fun saveClass(
        @Body danceClass: DanceClass
    )

    @DELETE("classes/{id}")
    suspend fun deleteClass(
        @Path("id") id: String
    )


    // --- PROFILE ---
    @GET("users/me")
    suspend fun getProfile(): UserProfile

    @PUT("users/me")
    suspend fun updateProfile(
        @Body profile: UserProfile
    )


    // --- SPOTIFY SEARCH ---
    @GET("spotify/search_playlist")
    suspend fun searchSpotifyPlaylist(
        @Query("q") query: String
    ): PlaylistSearchResponse


    // --- HEALTH CHECK ---
    @GET("health")
    suspend fun health(): Map<String, String>
}
