package com.example.danceconnectapp.ui.screens

import com.example.danceconnectapp.data.model.DanceClass

internal data class RecommendedPlaylist(
    val publicationId: String?,
    val title: String,
    val instructor: String?,
    val imageUrl: String?,
    val url: String,
)

internal fun List<DanceClass>.recommendedPlaylists(): List<RecommendedPlaylist> =
    mapNotNull { publication ->
        val url = publication.playlistLink() ?: return@mapNotNull null
        RecommendedPlaylist(
            publicationId = publication.id?.takeIf { it.isNotBlank() },
            title = publication.title?.trim()?.takeIf { it.isNotEmpty() } ?: "Publicación sin título",
            instructor = publication.instructorName?.trim()?.takeIf { it.isNotEmpty() },
            imageUrl = remotePublicationImageUrl(publication.imageUrl),
            url = url,
        )
    }.distinctBy { it.publicationId ?: it }
