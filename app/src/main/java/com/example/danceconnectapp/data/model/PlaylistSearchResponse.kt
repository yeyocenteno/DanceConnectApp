package com.example.danceconnectapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Contenedor para la respuesta de búsqueda de playlists,
 * que encapsula la lista de resultados.
 */
data class PlaylistSearchResponse(
    // IMPORTANTE: El nombre "playlists" (o el que uses) debe coincidir con la clave
    // principal en el JSON que devuelve tu backend para la lista de resultados.
    @SerializedName("playlists")
    val playlists: List<Playlist>
)