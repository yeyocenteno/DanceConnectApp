package com.example.danceconnectapp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.danceconnectapp.R

val LightBackgroundColor = Color(0xFFF0F0F0)

// --- Botón de Google adaptado a idToken ---
@Composable
fun GoogleLoginButton(onClick: (String) -> Unit) {
    val buttonColor = Color.White
    val contentColor = Color(0xFF555555)

    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = buttonColor),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(52.dp)
            .clickable {
                // 💡 Para pruebas enviamos un token fake
                onClick("FAKE_ID_TOKEN_FOR_TESTING")
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_google),
                contentDescription = "Google Logo",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Iniciar sesión con Google",
                color = contentColor,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
        }
    }
}

// --- Botón de Invitado sin cambios ---
@Composable
fun GuestLoginButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(52.dp)
            .padding(top = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent),
        border = ButtonDefaults.outlinedButtonBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(Color.Black),
            width = 1.dp
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = "Ingresar como Invitado",
            color = Color.Black,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
    }
}

// --- Pantalla de Login adaptada ---
@Composable
fun LoginScreen(
    onGoogleSignIn: (String) -> Unit = {},
    onGuestSignIn: () -> Unit = {}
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
            .background(LightBackgroundColor)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentPhrase,
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFF6A6A6A),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-40).dp)
                    .graphicsLayer { this.alpha = alpha.value }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Image(
                painter = painterResource(id = R.drawable.logo_prueba),
                contentDescription = "Logo de DanceConnect",
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(64.dp))

            GoogleLoginButton(onClick = onGoogleSignIn)

            Spacer(modifier = Modifier.height(16.dp))

            GuestLoginButton(onClick = onGuestSignIn)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "¿No tienes cuenta? Regístrate",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { /* Ir a pantalla de registro */ }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen()
}
