package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.example.danceconnectapp.R

@Composable
internal fun KonectArtLogo(width: Dp, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Image(
        painter = painterResource(R.drawable.konectart_wordmark),
        contentDescription = "KonectArt",
        colorFilter = if (colors.surface.luminance() < 0.5f) ColorFilter.tint(colors.primary) else null,
        modifier = modifier.width(width).aspectRatio(1270f / 612f)
    )
}
