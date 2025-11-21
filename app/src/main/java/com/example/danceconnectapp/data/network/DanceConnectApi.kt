package com.example.danceconnectapp.data.network

import retrofit2.http.GET
import retrofit2.http.Path

interface DanceConnectApi {
    @GET("users/{id}")
    suspend fun getUser(@Path("id") userId: String): UserResponse

    @GET("classes")
    suspend fun getAllClasses(): List<ClassResponse>

    // Agrega los demás endpoints según tu backend
}
