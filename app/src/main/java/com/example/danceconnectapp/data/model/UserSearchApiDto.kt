package com.example.danceconnectapp.data.dto

import com.google.gson.annotations.SerializedName

// DTO para mapear la respuesta del backend
data class UserSearchApiDto(
    @SerializedName("id") val id: String,
    @SerializedName("username") val username: String,
    @SerializedName("profile_image_url") val profileImageUrl: String? // La URL de la foto de perfil
)

// DTO para la lista de resultados si el API envuelve la lista en un objeto
// Ejemplo: { "users": [{...}, {...}] }
// Si el API devuelve directamente una lista ([{...}, {...}]), no necesitas este wrapper.
/*
data class UserSearchResponse(
    @SerializedName("users") val users: List<UserSearchApiDto>
)
*/