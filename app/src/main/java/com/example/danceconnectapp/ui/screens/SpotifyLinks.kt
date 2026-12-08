package com.example.danceconnectapp.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

internal fun Context.openSpotifyLink(value: String?) {
    val url = safeSpotifyUrl(value)
    if (url == null) {
        Toast.makeText(this, "El enlace de Spotify no es válido.", Toast.LENGTH_SHORT).show()
        return
    }

    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url).normalizeScheme())
        .addCategory(Intent.CATEGORY_BROWSABLE)
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "No hay una aplicación para abrir el enlace de Spotify.", Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(this, "No se pudo abrir el enlace de Spotify.", Toast.LENGTH_SHORT).show()
    }
}
