package com.example.danceconnectapp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.danceconnectapp.R // Asegúrate de que esta importación sea correcta

// --- Botón de Google Modificado ---
@Composable
fun GoogleLoginButton(onClick: () -> Unit) {
    val buttonColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = buttonColor),
        modifier = Modifier
            // 💡 Más ancho
            .fillMaxWidth(0.85f)
            .height(52.dp) // Ligeramente más pequeño
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                // 💡 Más padding horizontal (mayor espacio interno)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_google),
                contentDescription = "Google Logo",
                modifier = Modifier.size(20.dp) // Icono ligeramente más pequeño
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Iniciar sesión con Google",
                color = contentColor,
                fontWeight = FontWeight.Medium,
                // 💡 Tipografía más pequeña
                fontSize = 15.sp
            )
        }
    }
}

// --- Botón de Invitado Modificado ---
@Composable
fun GuestLoginButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            // 💡 Más ancho
            .fillMaxWidth(0.85f)
            .height(52.dp) // Ligeramente más pequeño
            .padding(top = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent),
        border = ButtonDefaults.outlinedButtonBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.onSurface),
            width = 1.dp
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = "Ingresar como Invitado",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            // 💡 Tipografía más pequeña
            fontSize = 15.sp
        )
    }
}

// --- Pantalla de Login Principal ---

@Composable
fun LoginScreen(
    onGoogleSignIn: () -> Unit = {},
    onGuestSignIn: () -> Unit = {},
    onRegister: () -> Unit = {}
) {
    val welcomePhrases = remember {
        listOf(
            "¡Qué bueno tenerte aquí!",
            "El escenario te espera.",
            "Desata tu ritmo interior."
        )
    }
    val currentPhrase = remember { welcomePhrases.random() }

    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(1000))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KonectArtLogo(width = 224.dp)

            Text(
                text = currentPhrase,
                // 💡 Tipografía más pequeña
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().graphicsLayer { this.alpha = alpha.value }
            )

            GoogleLoginButton(onClick = onGoogleSignIn)
            GuestLoginButton(onClick = onGuestSignIn)
            TextButton(onClick = onRegister) {
                Text("¿No tienes cuenta? Regístrate", textAlign = TextAlign.Center)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen()
}
