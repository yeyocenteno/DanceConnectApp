package com.example.danceconnectapp.ui.theme

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberPlatformOverscrollFactory
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.danceconnectapp.R // Asegúrate de importar el archivo R de tu proyecto
import com.example.danceconnectapp.data.ArtDisciplines

// 1. Define la Familia de Fuentes Inter
val InterFontFamily = FontFamily(
    // Asigna cada archivo de la carpeta res/font a su peso respectivo
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    // Puedes añadir otros pesos si los necesitas (ej: Light, ExtraBold)
)

// 2. Define la Tipografía de la App usando Inter
val AppTypography = Typography(
    // Aplica la fuente Inter a todos los estilos de texto predeterminados de Material 3
    displayLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 57.sp),
    displayMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 45.sp),
    displaySmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 36.sp),

    // Títulos (úsalo para encabezados grandes, como en TopAppBar)
    headlineLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 32.sp),
    headlineMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp),
    headlineSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),

    // Títulos de Tarjetas/Botones/Elementos de lista importantes
    titleLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),

    // Cuerpo (el texto principal de la interfaz)
    bodyLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp),

    // Labels/Etiquetas pequeñas (chips, botones pequeños, fechas de notificación)
    labelLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

@Composable
fun DanceConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
    ) {
        val overscroll = rememberPlatformOverscrollFactory(glowColor = colors.onSurfaceVariant.copy(alpha = 0.24f))
        CompositionLocalProvider(LocalOverscrollFactory provides overscroll, content = content)
    }
}

@Composable
internal fun disciplineAccent(name: String?): Color {
    val colors = MaterialTheme.colorScheme
    val discipline = ArtDisciplines.findByName(name) ?: return colors.primary
    return if (colors.surface.luminance() < 0.5f) discipline.darkAccent else discipline.lightAccent
}
