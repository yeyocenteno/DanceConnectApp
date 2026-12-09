package com.example.danceconnectapp

import com.example.danceconnectapp.ui.screens.FeedDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DiscoveryAccessTest {
    @Test
    fun guestsMustSignInForEventsSearchAndMusic() {
        assertEquals("ver eventos", FeedDestination.EVENTS.requiredAccountAction(isGuest = true))
        assertEquals("buscar publicaciones y usuarios", FeedDestination.SEARCH.requiredAccountAction(isGuest = true))
        assertEquals("descubrir música", FeedDestination.MUSIC.requiredAccountAction(isGuest = true))
    }

    @Test
    fun signedInUsersCanOpenDiscoveryDestinations() {
        FeedDestination.entries.forEach { assertNull(it.requiredAccountAction(isGuest = false)) }
    }
}
