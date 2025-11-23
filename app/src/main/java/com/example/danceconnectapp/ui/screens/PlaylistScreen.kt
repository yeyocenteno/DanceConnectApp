package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.danceconnectapp.data.model.Playlist

// --- Función Principal Actualizada sin TopAppBar ---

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
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // --- Barra de Búsqueda Minimalista con Icono de Regreso ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Spacer(modifier = Modifier.width(8.dp))

                // Campo de Búsqueda (Ocupa el espacio restante)
                OutlinedTextField(
                    value = currentQuery,
                    onValueChange = onQueryChanged,
                    placeholder = { Text("Buscar playlists en Spotify") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .weight(1f) // Esto permite que el TextField ocupe el espacio disponible
                        .heightIn(min = 50.dp)
                )
            }

            // --- Contenido Principal (Indicadores de Estado / Lista de Resultados) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp) // Padding horizontal para el contenido
            ) {
                when {
                    isLoading -> {
                        // Muestra el spinner si está cargando
                        Box(modifier = Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    error != null -> {
                        // Muestra el error
                        Text(
                            text = "Error: $error",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                    playlists.isEmpty() && currentQuery.isNotBlank() && !isLoading -> {
                        // Muestra mensaje si no hay resultados
                        Text(
                            text = "No se encontraron resultados para '$currentQuery'.",
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                    playlists.isEmpty() && currentQuery.isBlank() -> {
                        // Mensaje de inicio
                        Text(
                            text = "Empieza a escribir para buscar playlists de danza en Spotify o desliza para ver las playlists de las clases públicas.",
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                    else -> {
                        // Título para Playlists de Clases
                        if (currentQuery.isBlank()) {
                            Text(
                                text = "Playlists Destacadas de Clases Públicas",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }

                        // Lista de Resultados
                        LazyColumn(
                            contentPadding = PaddingValues(top = 8.dp),
                            modifier = Modifier.fillMaxSize().padding(horizontal = 0.dp)
                        ) {
                            items(playlists) { playlist ->
                                // PASAR LA ACCIÓN AL ITEM
                                PlaylistListItem(
                                    playlist = playlist,
                                    onPlaylistClicked = onPlaylistClicked // Pasa el callback
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// Mantenemos la función PlaylistListItem moderna y sin cambios
@Composable
fun PlaylistListItem(
    playlist: Playlist,
    onPlaylistClicked: (String) -> Unit // Recibirá el URI de la playlist
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlaylistClicked(playlist.externalUrl) } // Llama al nuevo callback con el URI
            .clip(RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen de la Playlist
            AsyncImage(
                model = playlist.imageUrl,
                contentDescription = "Portada de ${playlist.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))

            // Información
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.tracksCount} canciones",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            // Icono de flecha
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir playlist",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}