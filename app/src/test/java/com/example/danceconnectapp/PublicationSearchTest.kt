package com.example.danceconnectapp

import com.example.danceconnectapp.data.model.DanceClass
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
    fun emptyQueryKeepsPublicationsInFeedOrder() {
        assertEquals(publications, publications.matchingPublications("  \t"))
    }
}
