package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.example.danceconnectapp.R

@Composable
internal fun DanceConnectLogo(size: Dp, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (colors.surface.luminance() < 0.5f) {
            // The wordmark occupies the central band of the transparent artwork.
            Box(
                Modifier
                    .size(width = size * 0.82f, height = size * 0.42f)
                    .background(colors.inverseSurface, RoundedCornerShape(size * 0.08f))
            )
        }
        Image(
            painter = painterResource(R.drawable.logo_prueba),
            contentDescription = "DanceConnect",
            colorFilter = ColorFilter.tint(Color.Black),
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
internal fun KonectArtLogo(width: Dp, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier.width(width).aspectRatio(1270f / 612f),
        contentAlignment = Alignment.Center
    ) {
        if (colors.surface.luminance() < 0.5f) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f)
                    .offset(y = width * 0.025f)
                    .background(colors.inverseSurface, RoundedCornerShape(width * 0.06f))
            )
        }
        Image(
            painter = painterResource(R.drawable.konectart_wordmark),
            contentDescription = "KonectArt",
            modifier = Modifier.matchParentSize()
        )
    }
}
