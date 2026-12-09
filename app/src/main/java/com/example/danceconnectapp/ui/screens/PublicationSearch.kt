package com.example.danceconnectapp.ui.screens

import com.example.danceconnectapp.data.model.DanceClass
import java.text.Normalizer
import java.util.Locale

private val accents = Regex("\\p{M}+")
private val wordSeparators = Regex("[^\\p{L}\\p{N}]+")
private val spaces = Regex(" +")

private class PublicationQuery(query: String) {
    private val normalized = query.searchText()
    private val terms = normalized.split(spaces)
    private val compact = normalized.replace(" ", "")

    fun matches(fields: List<String>): Boolean {
        if (normalized.isEmpty()) return true
        val normalizedFields = fields.map(String::searchText)
        return terms.all { term -> normalizedFields.any { term in it } } ||
            normalizedFields.any { compact in it.replace(" ", "") }
    }
}

internal fun List<DanceClass>.matchingPublications(query: String): List<DanceClass> {
    val search = PublicationQuery(query)
    return filter { publication ->
        search.matches(
            listOfNotNull(
                publication.title,
                publication.discipline,
                publication.subdiscipline,
                publication.style,
                publication.instructorName,
                publication.publisherUsername,
                publication.description,
                publication.location,
                publication.address
            )
        )
    }
}

internal data class DiscoveryPerson(
    val name: String,
    val userId: String? = null,
    val imageUrl: String? = null
)

internal fun List<DanceClass>.matchingPeople(query: String, accounts: List<SearchUser>): List<DiscoveryPerson> {
    val search = PublicationQuery(query)
    val creators = mapNotNull { publication ->
        val username = publication.publisherUsername?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val id = publication.publisherId?.takeIf { it.isNotBlank() }
        DiscoveryPerson(username, id, publication.publisherImageUrl)
    }
    val instructors = mapNotNull { publication ->
        val name = publication.instructorName?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        DiscoveryPerson(name)
    }
    val remotePeople = accounts.filter { it.username.isNotBlank() && it.id.isNotBlank() }
        .map { DiscoveryPerson(it.username, it.id, it.imageUrl) }
    val people = (remotePeople + creators).distinctBy { it.userId ?: it.name.searchText() }
    val knownNames = people.map { it.name.searchText() }.toSet()
    return people.filter { person -> person in remotePeople || search.matches(listOf(person.name)) } +
        instructors.distinctBy { it.name.searchText() }.filter {
            it.name.searchText() !in knownNames && search.matches(listOf(it.name))
        }
}

private fun String.searchText(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(accents, "")
        .lowercase(Locale.ROOT)
        .replace(wordSeparators, " ")
        .trim()
