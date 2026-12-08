package com.example.danceconnectapp

import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.screens.recommendedPlaylists
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistDiscoveryTest {
    @Test
    fun recommendationsUseLoadedClassesAndEventsWithValidLinks() {
        val classUrl = "https://open.spotify.com/playlist/class-music?si=abc"
        val eventUrl = "https://open.spotify.com/playlist/event-music"
        val cover = "https://images.example.invalid/music.png"
        val danceClass = DanceClass(
            id = "class", title = " Bachata inicial ", instructorName = " Ana Pérez ", imageUrl = cover,
            spotifyPlaylistUrl = " $classUrl ",
        )
        val event = DanceClass(
            id = "event", postType = "event", title = "Show de salsa", instructorName = "Luis Gómez",
            imageUrl = "content://media/images/1", spotifyPlaylistUrl = eventUrl,
        )

        val recommendations = listOf(
            danceClass,
            DanceClass(spotifyPlaylistUrl = "https://open.spotify.com.example.invalid/playlist/error"),
            DanceClass(spotifyPlaylistUrl = "http://open.spotify.com/playlist/error"),
            DanceClass(spotifyPlaylistUrl = "  "),
            event,
            event.copy(),
        ).recommendedPlaylists()

        assertEquals(listOf("Bachata inicial", "Show de salsa"), recommendations.map { it.title })
        assertEquals(listOf("Ana Pérez", "Luis Gómez"), recommendations.map { it.instructor })
        assertEquals(listOf(classUrl, eventUrl), recommendations.map { it.url })
        assertEquals(cover, recommendations[0].imageUrl)
        assertNull(recommendations[1].imageUrl)
    }

    @Test
    fun recommendationWithoutInstructorKeepsItOptional() {
        val recommendation = listOf(
            DanceClass(instructorName = " ", spotifyPlaylistUrl = "https://open.spotify.com/playlist/example")
        ).recommendedPlaylists().single()

        assertEquals("Publicación sin título", recommendation.title)
        assertNull(recommendation.instructor)
    }
}
