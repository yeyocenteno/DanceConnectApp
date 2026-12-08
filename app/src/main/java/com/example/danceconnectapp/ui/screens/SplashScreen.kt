package com.example.danceconnectapp.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.example.danceconnectapp.R // Asegúrate de tener tu logo en el directorio res/drawable
import kotlinx.coroutines.delay
import androidx.compose.animation.core.*

private const val SPLASH_DURATION_MS = 1500L // Duración del splash, incluyendo animación.

@Composable
fun SplashScreen(
    onTimeout: (isLoggedIn: Boolean) -> Unit // Función para llamar al terminar
) {
    // 1. Estado para controlar la escala del logo
    var scale by remember { mutableStateOf(0f) }

    // 2. Animación de escala
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy, // rebote
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScaleAnimation"
    )


    // 3. Efecto de lanzamiento (Corrutina) para manejar la lógica de tiempo y navegación
    LaunchedEffect(key1 = true) {
        // Inicia la animación de crecimiento
        scale = 1f

        // Espera un tiempo total (la animación se ejecuta en este lapso)
        delay(SPLASH_DURATION_MS)

        // 4. Lógica de verificación de sesión (Placeholder)
        // Aquí debes llamar a tu manager de autenticación real.
        val isLoggedIn = checkUserSession()

        // 5. Notifica al NavController que el splash ha terminado
        onTimeout(isLoggedIn)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        //
        Image(
            // 🚨 Reemplaza R.drawable.ic_launcher_foreground con la ID real de tu logo.
            painter = painterResource(id = R.drawable.logo_prueba),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            contentDescription = "Logo de DanceConnect",
            modifier = Modifier
                .size(200.dp)
                .scale(animatedScale) // Aplica la escala animada
        )
    }
}

/**
 * ⚠️ Placeholder para la verificación de sesión real.
 * Debes reemplazar esto con tu lógica de backend/SDK.
 */
private fun checkUserSession(): Boolean {
    // Implementación REAL:
    // 1. Verificar si hay un token de acceso guardado (SharedPreferences, DataStore, etc.).
    // 2. (Opcional) Verificar la validez del token llamando a una API simple (e.g., /user/me).

    // De momento, simularemos que no hay sesión activa.
    return false
}