package com.example.danceconnectapp

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.danceconnectapp.data.ArtDisciplines
import com.example.danceconnectapp.ui.theme.DarkColorScheme
import com.example.danceconnectapp.ui.theme.LightColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DanceConnectPaletteTest {
    @Test
    fun textAndActiveControlsMeetAaContrastInBothThemes() {
        for ((theme, colors) in listOf("claro" to LightColorScheme, "oscuro" to DarkColorScheme)) {
            assertContrast(theme, "botón principal", colors.onPrimary, colors.primary)
            assertContrast(theme, "botón secundario", colors.onSecondary, colors.secondary)
            assertContrast(theme, "selección", colors.onPrimaryContainer, colors.primaryContainer)
            assertContrast(theme, "distintivo secundario", colors.onSecondaryContainer, colors.secondaryContainer)
            assertContrast(theme, "distintivo terciario", colors.onTertiaryContainer, colors.tertiaryContainer)
            assertContrast(theme, "error", colors.onErrorContainer, colors.errorContainer)
            assertContrast(theme, "encabezado", colors.primary, colors.background)
            assertContrast(theme, "texto principal", colors.onBackground, colors.background)
            assertContrast(theme, "texto en listas y diálogos", colors.onSurface, colors.surface)
            assertContrast(theme, "texto secundario", colors.onSurfaceVariant, colors.surfaceContainerHighest)
            assertContrast(theme, "enlace de Spotify", colors.secondary, colors.surface)
        }
    }

    @Test
    fun konectArtWordmarkHasContrastWithoutAPlate() {
        assertContrast("claro", "logotipo", Color(0xFF4339AA), LightColorScheme.surface)
        assertContrast("oscuro", "logotipo", DarkColorScheme.primary, DarkColorScheme.surface)
        assertContrast("oscuro", "logotipo", DarkColorScheme.primary, DarkColorScheme.background)
    }

    @Test
    fun backgroundsAndAllSurfaceContainersHaveNoHueOrElevationTint() {
        for (colors in listOf(LightColorScheme, DarkColorScheme)) {
            val surfaces = listOf(
                colors.background, colors.surface, colors.surfaceVariant, colors.surfaceDim, colors.surfaceBright,
                colors.surfaceContainerLowest, colors.surfaceContainerLow, colors.surfaceContainer,
                colors.surfaceContainerHigh, colors.surfaceContainerHighest,
            )
            surfaces.forEach { color ->
                assertEquals(color.red, color.green, 0f)
                assertEquals(color.red, color.blue, 0f)
            }
            assertEquals(0f, colors.surfaceTint.alpha, 0f)
        }
    }

    @Test
    fun disciplineAccentsRemainDistinguishableOnCardSurfaces() {
        for (discipline in ArtDisciplines.all) {
            assertContrast("claro", discipline.name, discipline.lightAccent, LightColorScheme.surface, 3.0)
            assertContrast("oscuro", discipline.name, discipline.darkAccent, DarkColorScheme.surface, 3.0)
        }
    }

    private fun assertContrast(theme: String, role: String, ink: Color, surface: Color, minimum: Double = 4.5) {
        val luminances = listOf(ink.luminance().toDouble(), surface.luminance().toDouble())
        val ratio = (luminances.max() + 0.05) / (luminances.min() + 0.05)
        assertTrue("$theme / $role tiene contraste $ratio", ratio >= minimum)
    }
}
