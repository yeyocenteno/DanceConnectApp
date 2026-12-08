package com.example.danceconnectapp.ui.screens

import com.example.danceconnectapp.data.model.DanceClass
import java.text.Normalizer
import java.util.Locale

private val accents = Regex("\\p{M}+")
private val spaces = Regex("\\s+")

internal fun List<DanceClass>.matchingPublications(query: String): List<DanceClass> {
    if (query.isBlank()) return this
    val terms = query.searchText().trim().split(spaces)
    return filter { publication ->
        val searchableText = listOfNotNull(
            publication.title,
            publication.discipline,
            publication.subdiscipline,
            publication.style,
            publication.instructorName,
            publication.description,
            publication.location,
            publication.address
        ).joinToString(" ").searchText()
        terms.all { it in searchableText }
    }
}

private fun String.searchText(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(accents, "")
        .lowercase(Locale.ROOT)
