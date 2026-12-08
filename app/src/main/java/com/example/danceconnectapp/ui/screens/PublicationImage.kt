package com.example.danceconnectapp.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
internal fun PublicationImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderIcon: ImageVector = Icons.Outlined.Image,
    accent: Color = MaterialTheme.colorScheme.primary,
) {
    val remoteUrl = remember(imageUrl) { remotePublicationImageUrl(imageUrl) }
    var loaded by remember(remoteUrl) { mutableStateOf(false) }
    Box(modifier.background(accent.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
        if (!loaded) {
            Icon(placeholderIcon, contentDescription = "Imagen no disponible", tint = accent, modifier = Modifier.size(36.dp))
        }
        if (remoteUrl != null) {
            AsyncImage(
                model = remoteUrl,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.matchParentSize(),
                onLoading = { loaded = false },
                onSuccess = { loaded = true },
                onError = { loaded = false },
            )
        }
    }
}
