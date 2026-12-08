package com.example.danceconnectapp

import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.screens.cardDateLabel
import com.example.danceconnectapp.ui.screens.locationLabel
import com.example.danceconnectapp.ui.screens.playlistLink
import com.example.danceconnectapp.ui.screens.priceLabel
import com.example.danceconnectapp.ui.screens.remotePublicationImageUrl
import com.example.danceconnectapp.ui.screens.scheduleLabel
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PublicationPresentationTest {
    @Test
    fun classAndEventUseTheSameCompactDateInMexicoCity() {
        for (type in listOf("class", "event")) {
            val publication = DanceClass(
                postType = type, eventDate = "2027-02-25T03:30:00+00:00", publishDate = "2027-02-24",
            )
            assertEquals("24 feb 2027", publication.cardDateLabel())
            assertEquals("24 feb 2027", publication.copy(date = "2027-02-24").cardDateLabel())
        }
    }

    @Test
    fun cardAcceptsAnExplicitLegacyDateWhenItDiffersFromThePublicationDay() {
        assertEquals("24 feb 2027", DanceClass(date = "2027-02-24", publishDate = "2027-02-20").cardDateLabel())
        assertEquals("24 feb 2027", DanceClass(date = "2027-02-24").cardDateLabel())
    }

    @Test
    fun unscheduledAndInvalidDatesDoNotAppearOnCards() {
        val publication = DanceClass(publishDate = "2027-02-24")
        assertNull(publication.cardDateLabel())
        assertNull(publication.copy(date = "2027-02-24").cardDateLabel())
        assertNull(publication.copy(date = "2027-02-23").cardDateLabel())
        assertNull(publication.copy(date = "2027-02-30", eventDate = "no válida").cardDateLabel())
    }

    @Test
    fun classAndEventShowFreePaidOrNoPrice() {
        for (type in listOf("class", "event")) {
            val publication = DanceClass(postType = type)
            assertEquals("Gratis", publication.copy(isFree = true).priceLabel())
            assertEquals("Gratis", publication.copy(free = true, price = 150.0).priceLabel())
            assertEquals("Gratis", publication.copy(price = 0.0).priceLabel())
            assertEquals("150.50 MXN", publication.copy(price = 150.5, currency = "mxn").priceLabel())
            assertEquals("150.00 USD", publication.copy(price = 150.0, currency = "USD").priceLabel())
            assertNull(publication.priceLabel())
        }
    }

    @Test
    fun locationPrefersAddressAndOmitsBlankValues() {
        assertEquals("Calle Uno", DanceClass(address = " Calle Uno ", location = "Teatro").locationLabel())
        assertEquals("Teatro", DanceClass(address = "  ", location = " Teatro ").locationLabel())
        assertNull(DanceClass(location = " ").locationLabel())
    }

    @Test
    fun playlistOnlyUsesHttpsSpotifyLinks() {
        val url = "https://open.spotify.com/playlist/test?si=123"
        assertEquals(url, DanceClass(spotifyPlaylistUrl = " $url ").playlistLink())
        for (invalid in listOf(null, "", "  ", "spotify:playlist:test", "https://open.spotify.com.example.invalid/test",
            "http://open.spotify.com/test", "https://user@open.spotify.com/test", "https://open.spotify.com:8080/test")) {
            assertNull(invalid, DanceClass(spotifyPlaylistUrl = invalid).playlistLink())
        }
    }

    @Test
    fun unavailablePublicationImagesUsePlaceholderInsteadOfLocalUris() {
        for (url in listOf(null, "", "  ", "content://media/images/1", "file:///tmp/image.jpg", "https://")) {
            assertNull(url, remotePublicationImageUrl(url))
        }
        val remote = "https://images.example.invalid/evento.png"
        assertEquals(remote, remotePublicationImageUrl(remote))
    }

    @Test
    fun detailReadsPublishedFieldsFromBackendJson() {
        val publication = Gson().fromJson(
            """{
                "instructorName":"Ana Pérez", "postType":"event", "price":150.5, "currency":"MXN",
                "isFree":false, "free":false, "address":"Calle Uno", "location":"Teatro",
                "spotifyPlaylistUrl":"https://open.spotify.com/playlist/test",
                "eventDate":"2026-12-17T00:00:00+00:00", "publishDate":"2026-12-08",
                "date":"2026-12-16", "startTime":"18:00", "endTime":"20:00"
            }""", DanceClass::class.java
        )
        assertTrue(publication.isEvent)
        assertEquals("Ana Pérez", publication.instructorName)
        assertEquals("150.50 MXN", publication.priceLabel())
        assertEquals("Calle Uno", publication.locationLabel())
        assertEquals("https://open.spotify.com/playlist/test", publication.playlistLink())
        assertEquals("2026-12-17T00:00:00+00:00", publication.eventDate)
        assertEquals("2026-12-08", publication.publishDate)
        assertEquals("18:00 – 20:00", publication.scheduleLabel())
    }
}
