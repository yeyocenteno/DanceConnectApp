package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.danceconnectapp.data.model.Playlist
import com.example.danceconnectapp.ui.theme.AppBackground
import com.example.danceconnectapp.ui.theme.ElegantBrown

// --- Función Auxiliar para el Fondo Degradado ---
@Composable
private fun BackgroundGradient(content: @Composable () -> Unit) {
    // Definición de colores para un degradado sutil de gris a gris muy claro
    // Esto simula el fondo oscuro de la imagen que mostraste.
    val darkGray = Color(0xFF989898)
    val midGray = Color(0xFFEAEAEA)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(darkGray, midGray, midGray)
                )
            )
    ) {
        content()
    }
}


// --- Función Principal Actualizada ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistScreen(
    playlists: List<Playlist>,
    currentQuery: String,
    isLoading: Boolean,
    error: String?,
    onQueryChanged: (String) -> Unit,
    onBackClick: () -> Unit,
    onPlaylistClicked: (String) -> Unit
) {
    // 1. Aplicamos el fondo degradado a toda la pantalla
    BackgroundGradient {
        Scaffold(
            containerColor = Color.Transparent, // Hacemos el Scaffold transparente para ver el fondo
            contentColor = Color.White // Aseguramos que el contenido general sea blanco
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // --- Barra de Búsqueda Minimalista ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Campo de Búsqueda
                    OutlinedTextField(
                        value = currentQuery,
                        onValueChange = onQueryChanged,
                        placeholder = { Text("Buscar playlists en Spotify", color = Color.LightGray) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color.LightGray) },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            // 🛑 CAMBIO: Color del foco (ElegantBrown)
                            focusedBorderColor = AppBackground, // Asumimos ElegantBrown mapeado a primary
                            unfocusedBorderColor = Color(0xFF555555), // Gris oscuro para borde no enfocado
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color(0xFFFFFFFF), // Fondo oscuro para el campo de texto
                            unfocusedContainerColor = Color(0xFFFFFFFF),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                    )
                }

                // --- Contenido Principal (Indicadores de Estado / Lista de Resultados) ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    when {
                        isLoading -> {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        error != null -> {
                            Text(
                                text = "Error: $error",
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 16.dp)
                            )
                        }
                        playlists.isEmpty() && currentQuery.isNotBlank() && !isLoading -> {
                            Text(
                                text = "No se encontraron resultados para '$currentQuery'.",
                                modifier = Modifier.padding(top = 16.dp),
                                color = Color.LightGray
                            )
                        }
                        playlists.isEmpty() && currentQuery.isBlank() -> {
                            Text(
                                text = "Empieza a escribir para buscar playlists de danza en Spotify.",
                                modifier = Modifier.padding(top = 16.dp),
                                color = Color.LightGray
                            )
                        }
                        else -> {
                            // Título para Playlists de Clases
                            if (currentQuery.isBlank()) {
                                Text(
                                    text = "Playlists Destacadas",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                                )
                            }

                            // Lista de Resultados con las tarjetas Modernas
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 16.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(playlists.chunked(2)) { pair ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        pair.forEach { playlist ->
                                            ModernPlaylistCard(
                                                playlist = playlist,
                                                onPlaylistClicked = onPlaylistClicked,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (pair.size > 1 && playlist == pair.first()) {
                                                Spacer(modifier = Modifier.width(16.dp))
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


/**
 * Tarjeta de Diseño Minimalista y Moderno (Estilo Grid 2xN)
 */
@Composable
fun ModernPlaylistCard(
    playlist: Playlist,
    onPlaylistClicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onPlaylistClicked(playlist.externalUrl) },
        shape = RoundedCornerShape(12.dp),
        // 🛑 CAMBIO: Fondo de la Card a Blanco
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            // 1. Imagen Grande (Cuadrada)
            AsyncImage(
                model = playlist.imageUrl,
                contentDescription = "Portada de ${playlist.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f) // Lo hace cuadrado
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Título
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                color = Color.Black, // Aseguramos texto negro sobre fondo blanco
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Subtítulo
            Text(
                text = "${playlist.tracksCount} canciones",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}