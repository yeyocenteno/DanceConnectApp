package com.example.danceconnectapp.ui.screens

import com.example.danceconnectapp.data.model.DanceClass
import java.net.URI
import java.net.URISyntaxException
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val mexicoCity = ZoneId.of("America/Mexico_City")
private val cardDateFormat = DateTimeFormatter.ofPattern("d MMM uuuu", Locale.forLanguageTag("es-MX"))

internal fun DanceClass.cardDateLabel(): String? {
    val displayedDay = date.asCalendarDay()
    val eventDay = eventDate?.trim()?.asScheduledDay()
    if (eventDay != null) return (displayedDay ?: eventDay).format(cardDateFormat)

    val publicationDay = publishDate.asCalendarDay()
    // publishDate is UTC, while the legacy date can hold the same or previous day in Mexico City.
    return displayedDay?.takeUnless { day ->
        publicationDay != null && publicationDay.toEpochDay() - day.toEpochDay() in 0L..1L
    }
        ?.format(cardDateFormat)
}

private fun String?.asCalendarDay(): LocalDate? = try {
    this?.trim()?.let(LocalDate::parse)
} catch (_: DateTimeParseException) {
    null
}

private fun String.asScheduledDay(): LocalDate? =
    runCatching { OffsetDateTime.parse(this).atZoneSameInstant(mexicoCity).toLocalDate() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(this).toLocalDate() }.getOrNull()
        ?: asCalendarDay()

internal fun DanceClass.priceLabel(): String? {
    if (isComplimentary) return "Gratis"
    val amount = price?.takeIf { it.isFinite() && it > 0 } ?: return null
    val code = currency?.trim()?.uppercase(Locale.ROOT)
        ?.takeIf { it.matches(Regex("[A-Z]{3}")) } ?: "MXN"
    val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-MX")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "${format.format(amount)} $code"
}

internal fun DanceClass.locationLabel(): String? =
    address?.trim()?.takeIf { it.isNotEmpty() } ?: location?.trim()?.takeIf { it.isNotEmpty() }

internal fun DanceClass.scheduleLabel(): String? {
    val start = startTime?.takeIf { it.isNotBlank() }
    val end = endTime?.takeIf { it.isNotBlank() }
    return when {
        start != null && end != null -> "$start – $end"
        start != null -> "Inicio $start"
        end != null -> "Fin $end"
        else -> null
    }
}

internal fun DanceClass.playlistLink(): String? = safeSpotifyUrl(spotifyPlaylistUrl)

internal fun safeSpotifyUrl(value: String?): String? = webUri(value)?.takeIf {
    it.scheme.equals("https", ignoreCase = true) &&
        it.host.equals("open.spotify.com", ignoreCase = true) && (it.port == -1 || it.port == 443)
}?.toASCIIString()

internal fun remotePublicationImageUrl(value: String?): String? = webUri(value)?.toASCIIString()

private fun webUri(value: String?): URI? = try {
    value?.trim()?.let(::URI)?.takeIf {
        it.host != null && it.rawUserInfo == null &&
            (it.scheme.equals("https", ignoreCase = true) || it.scheme.equals("http", ignoreCase = true))
    }
} catch (_: URISyntaxException) {
    null
}
