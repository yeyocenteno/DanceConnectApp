package com.example.danceconnectapp

import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.screens.DiscoveryPerson
import com.example.danceconnectapp.ui.screens.SearchUser
import com.example.danceconnectapp.ui.screens.matchingPeople
import com.example.danceconnectapp.ui.screens.matchingPublications
import org.junit.Assert.assertEquals
import org.junit.Test

class PublicationSearchTest {
    private val danceClass = DanceClass(
        title = "Técnica de ballet",
        discipline = "Danza",
        instructorName = "Lucía Gómez"
    )
    private val event = DanceClass(
        title = "Muestra de fin de año",
        postType = "event",
        location = "Sala José Limón",
        address = "Avenida Reforma"
    )
    private val publications = listOf(event, danceClass, DanceClass())

    @Test
    fun findsTitlesInClassesAndEventsWithoutRequiringAccentsOrCase() {
        assertEquals(listOf(danceClass), publications.matchingPublications("TECNICA"))
        assertEquals(listOf(event), publications.matchingPublications("fin de ano"))
    }

    @Test
    fun combinesSearchTermsAcrossPublicationFields() {
        assertEquals(listOf(danceClass), publications.matchingPublications("  danza   lucia "))
        assertEquals(listOf(event), publications.matchingPublications("limon reforma"))
    }

    @Test
    fun requiresEveryTermAndToleratesMissingFields() {
        assertEquals(emptyList<DanceClass>(), publications.matchingPublications("danza reforma"))
    }

    @Test
    fun matchesPartialTitlesAndUsernamesWithOrWithoutSeparators() {
        val publication = danceClass.copy(publisherUsername = "Snébia Caba")
        assertEquals(listOf(publication), listOf(publication).matchingPublications("snebiacaba"))
        assertEquals(listOf(publication), listOf(publication).matchingPublications("@snebia"))
        assertEquals(listOf(publication), listOf(publication).matchingPublications("bal"))
    }

    @Test
    fun mergesRemoteAccountsWithLocalCreatorsWithoutDuplicates() {
        val creator = danceClass.copy(publisherId = "u1", publisherUsername = "Snébia Caba")
        val accounts = listOf(SearchUser("u1", "Snébia Caba", "https://example.org/avatar.png"))
        val people = listOf(creator, creator).matchingPeople("snebiacaba", accounts)
        assertEquals(listOf(DiscoveryPerson("Snébia Caba", "u1", "https://example.org/avatar.png")), people)
    }

    @Test
    fun instructorWithoutAnAccountStillAppearsWithoutAProfileLink() {
        assertEquals(listOf(DiscoveryPerson("Lucía Gómez")), publications.matchingPeople("lucia gom", emptyList()))
    }

    @Test
    fun emptyQueryKeepsPublicationsInFeedOrder() {
        assertEquals(publications, publications.matchingPublications("  \t"))
    }
}
