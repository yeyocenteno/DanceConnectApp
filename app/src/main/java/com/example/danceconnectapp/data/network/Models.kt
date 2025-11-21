package com.example.danceconnectapp.data.network

import kotlinx.serialization.Serializable

// Modelo de usuario
@Serializable
data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    val profileImage: String? = null
)

// Modelo de clase
@Serializable
data class ClassResponse(
    val id: String,
    val title: String,
    val description: String,
    val teacherId: String,
    val durationMinutes: Int
)
