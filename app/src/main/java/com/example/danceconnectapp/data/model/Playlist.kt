package com.example.danceconnectapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo de datos para una sola Playlist (Lista de Reproducción)
 * Asume una estructura típica de Spotify o similar.
 */
data class Playlist(
    // ID único de la playlist, usado para referencia
    @SerializedName("id")
    val id: String,

    // Nombre que se muestra al usuario
    @SerializedName("name")
    val name: String,

    // URL a la imagen de portada
    @SerializedName("image_url")
    val imageUrl: String?,

    // Número de canciones
    @SerializedName("tracks_count")
    val tracksCount: Int,

    // URL externa para abrir en la plataforma de música (Spotify)
    @SerializedName("external_url")
    val externalUrl: String

    // Añade aquí cualquier otro campo relevante que devuelva tu API
)