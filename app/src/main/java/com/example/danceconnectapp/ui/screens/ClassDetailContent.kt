package com.example.danceconnectapp.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast // 🔥 CAMBIO SOLICITADO: Importar Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.danceconnectapp.R
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel
import com.example.danceconnectapp.ui.theme.ElegantBrown
import kotlinx.coroutines.runBlocking
import androidx.compose.ui.graphics.Color.Companion.Red

@Composable
fun ClassDetailContent(
    classId:String,
    danceClass: DanceClass,
    navController: NavController,
    viewModel: ClassDetailViewModel,
    onClose: () -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    publisherName: String = "User",
    publisherId: String?, // ID del usuario publicador
    publisherUsername: String?, // Nombre de usuario (ej: @bailarinx)
    publisherImageUrl: String?, // URL de la imagen de perfil
    onPublisherClick: (String) -> Unit, // Callback para navegar al perfil
    onDeleteClass: (String) -> Unit
) {
    val context = LocalContext.current
    val currentUserId by viewModel.currentUserId.collectAsState()
    val daysRemaining = getDaysRemaining(danceClass.date) // Calcular días restantes

    // 🔥 Bandera para verificar si el usuario actual es el publicador
    val isCurrentUserPublisher = currentUserId == danceClass.publisherId

    // 🔥 CAMBIO SOLICITADO: Lógica de Toast
    val showSoonMessage: () -> Unit = {
        Toast.makeText(context, "Función disponible próximamente", Toast.LENGTH_SHORT).show()
    }

    // TEMPORAL: Imprime estos valores para ver si coinciden
    LaunchedEffect(currentUserId, publisherId) {
        Log.d("DELETE_DEBUG", "Current User ID: $currentUserId")
        Log.d("DELETE_DEBUG", "Publisher ID: $publisherId")
        Log.d("DELETE_DEBUG", "Is Publisher: ${currentUserId == publisherId}")
    }

    // 🔥 ESTADO para controlar la visibilidad del diálogo de imagen completa
    var showFullScreenImage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        // Imagen Principal (AHORA CLICKEABLE)
        Box(
            modifier = Modifier
                .height(250.dp)
                .fillMaxWidth()
                // 🔥 HACER CLIC EN LA IMAGEN ABRE EL DIÁLOGO
                .clickable { showFullScreenImage = true }
        ) {
            Image(
                painter = rememberAsyncImagePainter(danceClass.imageUrl),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Degradado (sin cambios)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                        startY = 300f
                    ))
            )
            // Botones de cerrar y favorito (sin cambios)
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.5f))) { Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.White) }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.align(Alignment.TopStart).padding(8.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.5f))) { Icon(imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = "Toggle Favorite", tint = if (isFavorite) Color.Red else Color.White) }

            if (isCurrentUserPublisher && !danceClass.id.isNullOrEmpty()) {
                // 🔥 MODIFICACIÓN DE POSICIONAMIENTO Y ESPACIO
                IconButton(
                    onClick = { onDeleteClass(danceClass.id!!) },
                    modifier = Modifier
                        // Lo alineamos a la derecha
                        .align(Alignment.TopEnd)
                        // Ajustamos el padding derecho (end) para crear el espacio.
                        // El botón 'Cerrar' tiene 8.dp de padding + su tamaño.
                        // Usaremos 56.dp de offset para separarlo 8.dp del botón 'Cerrar'.
                        .padding(top = 8.dp, end = 59.dp)
                        .clip(CircleShape)
                        // Fondo rojo sutil
                        .background(Red.copy(alpha = 0.5f))
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Borrar Clase",
                        tint = Color.White
                    )
                }
            }

            Text(
                text = danceClass.title,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {

            // 1. USUARIO PUBLICADOR (sin cambios)
            // 🔥 1. USUARIO PUBLICADOR (NUEVA IMPLEMENTACIÓN)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !danceClass.publisherId.isNullOrEmpty()) {
                        val id = danceClass.publisherId
                        if (id != null) {
                            if (id == currentUserId) {
                                // 🔥 CORRECCIÓN: Usar la ruta de navegación real
                                navController.navigate("profile")
                                // Perfil propio
                            } else {
                                onPublisherClick(id)       // Perfil público
                            }
                        }
                    }
                    .padding(vertical = 4.dp)
            ) {
                // IMAGEN DE PERFIL CIRCULAR
                Image(
                    painter = rememberAsyncImagePainter(publisherImageUrl),
                    contentDescription = "Perfil de ${publisherUsername}",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape) // Recorte circular
                        .border(1.dp, ElegantBrown, CircleShape), // Borde café elegante
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Publicado por:",
                        fontWeight = FontWeight.Normal,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    // 🔥 NOMBRE DE USUARIO
                    Text(
                        text = publisherUsername ?: "username unknown", // ⬅️ Usar el operador Elvis
                        fontWeight = FontWeight.SemiBold,
                        color = ElegantBrown, // Resaltar el nombre de usuario
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Icono para indicar que es clickeable
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = "Ir al perfil",
                    tint = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            // 🔥 2. FECHA DESTACADA (Tarjeta con colores café)
            Card(
                modifier = Modifier.fillMaxWidth(),
                // 🔥 Cambio de colores a tonos café (ElegantBrown)
                colors = CardDefaults.cardColors(containerColor = ElegantBrown.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, ElegantBrown.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        Icons.Filled.CalendarToday,
                        contentDescription = "Fecha de Clase",
                        // 🔥 Ícono en color café
                        tint = ElegantBrown,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Fecha: ${danceClass.date}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    if (daysRemaining != null) {
                        Text(
                            text = if (daysRemaining == 0L) "¡HOY!" else "(${daysRemaining} Días Restantes)",
                            fontWeight = FontWeight.ExtraBold,
                            // 🔥 Texto de días restantes en color café
                            color = ElegantBrown,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider() // 🔥 CAMBIO SOLICITADO: Divider entre Fecha e Instructor
            Spacer(modifier = Modifier.height(16.dp))

            // 3. INFO INSTRUCTOR Y DESCRIPCIÓN (sin cambios)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.School, contentDescription = null, tint = ElegantBrown)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Instructor: ${danceClass.instructorName}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = ElegantBrown
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "${danceClass.style} - Nivel ${danceClass.difficulty}", color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Sobre la clase", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = danceClass.description, lineHeight = 22.sp, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(24.dp))

            // 4. BOTONES DE ACCIÓN
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // 🔥 CAMBIO SOLICITADO: Usar showSoonMessage en los clicks
                ActionButton(icon = Icons.Filled.EventAvailable, text = "Reservar", onClick = showSoonMessage)
                ActionButton(icon = Icons.Filled.Email, text = "Contactar", onClick = showSoonMessage)
                ActionButton(icon = Icons.Filled.Chat, text = "Mensaje", onClick = showSoonMessage)
            }

            // 🔥 NUEVO DIVIDER
            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(24.dp))


            // 🔥 5. SECCIÓN DE PLAYLIST DE SPOTIFY (MODIFICADA)
            if (danceClass.spotifyPlaylistUrl != null) {
                Text(text = "Música de la clase", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(danceClass.spotifyPlaylistUrl))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    // Asumiendo que spotify_logo_placeholder es el ícono SVG o PNG sin fondo.
                    Icon(
                        painter = painterResource(id = R.drawable.spotify_logo_placeholder),
                        contentDescription = "Abrir Playlist en Spotify",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir en Spotify", color = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // 🔥 DIÁLOGO DE IMAGEN COMPLETA
    if (showFullScreenImage) {
        FullScreenImageDialog(
            imageUrl = danceClass.imageUrl,
            onDismiss = { showFullScreenImage = false }
        )
    }
}

@Composable
fun ActionButton(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = text, tint = ElegantBrown, modifier = Modifier.size(36.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text, fontSize = 12.sp, color = ElegantBrown, fontWeight = FontWeight.Medium)
    }
}