package com.example.danceconnectapp.ui.screens

import com.example.danceconnectapp.data.model.DanceClass
import java.net.URI
import java.net.URISyntaxException
import java.text.NumberFormat
import java.util.Locale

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

internal fun DanceClass.playlistLink(): String? = webUri(spotifyPlaylistUrl)?.takeIf {
    it.scheme.equals("https", ignoreCase = true) &&
        it.host.equals("open.spotify.com", ignoreCase = true) && it.port in listOf(-1, 443)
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
