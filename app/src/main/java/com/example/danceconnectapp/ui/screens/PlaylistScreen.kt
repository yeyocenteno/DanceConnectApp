package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.danceconnectapp.data.model.Playlist

private val quickSearches = listOf("Hip-Hop", "Heels", "Contemporáneo", "Urbano", "Calentamiento", "Instrumental")

private enum class CoverAccent { INDIGO, TEAL, BLUE }

private data class PlaylistIdea(
    val title: String,
    val description: String,
    val discipline: String,
    val query: String,
    val cover: ImageVector,
    val accent: CoverAccent,
)

private val playlistIdeas = listOf(
    PlaylistIdea(
        "Activa el cuerpo", "Un ritmo progresivo para empezar a moverte.", "Calentamiento",
        "dance warm up clean", Icons.Outlined.LocalFireDepartment, CoverAccent.INDIGO,
    ),
    PlaylistIdea(
        "Marca el ritmo", "Bases con un pulso claro para repetir secuencias.", "Hip-Hop · Urbano",
        "hip hop dance practice", Icons.Outlined.Equalizer, CoverAccent.TEAL,
    ),
    PlaylistIdea(
        "Fluye sin letras", "Texturas suaves para improvisar y explorar contrastes.", "Contemporáneo",
        "contemporary dance instrumental", Icons.Outlined.SelfImprovement, CoverAccent.BLUE,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlaylistScreen(
    recommendations: List<RecommendedPlaylist>,
    playlists: List<Playlist>,
    currentQuery: String,
    isLoading: Boolean,
    error: String?,
    onQueryChanged: (String) -> Unit,
    onBackClick: () -> Unit,
    onPlaylistClicked: (String) -> Unit,
) {
    val results = remember(playlists) { playlists.filter { safeSpotifyUrl(it.externalUrl) != null } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            TopAppBar(
                title = { Text("Descubre música", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = currentQuery,
                onValueChange = onQueryChanged,
                label = { Text("Buscar playlists en Spotify") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = if (currentQuery.isEmpty()) null else {
                    {
                        IconButton(onClick = { onQueryChanged("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 12.dp),
            )

            if (currentQuery.isBlank()) {
                MusicDiscovery(recommendations, onQueryChanged, onPlaylistClicked)
            } else if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (error != null || results.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(if (error != null) "No se pudo buscar en Spotify." else "No encontramos playlists para esta búsqueda.")
                    if (error != null) {
                        TextButton(onClick = { onQueryChanged(currentQuery) }) { Text("Reintentar") }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(results) { playlist ->
                        PlaylistResultCard(playlist, onClick = { onPlaylistClicked(playlist.externalUrl) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MusicDiscovery(
    recommendations: List<RecommendedPlaylist>,
    onSearch: (String) -> Unit,
    onPlaylistClicked: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 2.dp, bottom = 22.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                MusicSectionTitle("Busca por estilo")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickSearches.forEach { style ->
                        SuggestionChip(
                            onClick = { onSearch(style) },
                            label = { Text(style) },
                            shape = RoundedCornerShape(18.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.surface),
                        )
                    }
                }
            }
        }
        item {
            MusicSectionTitle(
                "Recomendadas en clases y eventos",
                Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp),
            )
            if (recommendations.isEmpty()) {
                Text(
                    "Las playlists que se compartan en clases y eventos aparecerán aquí.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(recommendations) { playlist ->
                        RecommendedPlaylistCard(playlist) { onPlaylistClicked(playlist.url) }
                    }
                }
            }
        }
        item {
            MusicSectionTitle(
                "Para tu entrenamiento",
                Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp),
            )
        }
        items(playlistIdeas) { idea ->
            PlaylistIdeaCard(idea, onClick = { onSearch(idea.query) })
        }
    }
}

@Composable
private fun MusicSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = modifier)
}

@Composable
private fun RecommendedPlaylistCard(playlist: RecommendedPlaylist, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.width(246.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MusicCover(playlist.imageUrl)
                Column(Modifier.weight(1f)) {
                    MusicCardTitle(playlist.title)
                    playlist.instructor?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            TextButton(onClick = onOpen) { Text("Abrir en Spotify", color = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
private fun PlaylistIdeaCard(idea: PlaylistIdea, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val (coverColor, coverInk) = when (idea.accent) {
        CoverAccent.INDIGO -> colors.primaryContainer to colors.onPrimaryContainer
        CoverAccent.TEAL -> colors.secondaryContainer to colors.onSecondaryContainer
        CoverAccent.BLUE -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 10.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(64.dp).background(coverColor, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(idea.cover, contentDescription = null, tint = coverInk, modifier = Modifier.size(30.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(idea.discipline, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                MusicCardTitle(idea.title)
                Text(idea.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun PlaylistResultCard(playlist: Playlist, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MusicCover(playlist.imageUrl)
            Column(Modifier.weight(1f)) {
                MusicCardTitle(playlist.name)
                Text("${playlist.tracksCount} canciones", style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Abrir en Spotify", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun MusicCover(imageUrl: String?) {
    PublicationImage(
        imageUrl = imageUrl,
        contentDescription = null,
        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)),
        placeholderIcon = Icons.Outlined.MusicNote,
    )
}

@Composable
private fun MusicCardTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
}
