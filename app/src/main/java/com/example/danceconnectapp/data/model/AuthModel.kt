package com.example.danceconnectapp.data.model

import com.google.gson.annotations.SerializedName

// Lo que envías al servidor
data class GoogleLoginRequest(
    @SerializedName("id_token")
    val idToken: String
)

data class LoginResponse(
    // @SerializedName ayuda a mapear el JSON del backend a tu variable de Kotlin
    // Cambia el texto entre comillas "..." si tu backend usa nombres diferentes (ej: "access_token")

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("id")
    val userId: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("name")
    val name: String?, // Opcional, por si el backend también manda el nombre

    @SerializedName("is_new_user") // O el nombre que use tu backend (ej: needs_setup)
    val isNewUser: Boolean = false
)