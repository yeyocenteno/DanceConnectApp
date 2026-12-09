package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.danceconnectapp.data.model.DanceClass
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiscoverySearchScreen(
    publications: List<DanceClass>,
    publicationsLoading: Boolean,
    publicationsError: Boolean,
    onRetryPublications: () -> Unit,
    searchAccounts: suspend (String) -> List<SearchUser>,
    onBack: () -> Unit,
    onPersonSelected: (String) -> Unit,
    onPublicationSelected: (DanceClass) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val accountQuery = query.trim().removePrefix("@").trim()
    var remoteResult by remember(accountQuery) { mutableStateOf<Result<List<SearchUser>>?>(null) }
    val keyboard = LocalSoftwareKeyboardController.current
    val gridState = rememberLazyGridState()

    LaunchedEffect(accountQuery) {
        if (accountQuery.isEmpty()) return@LaunchedEffect
        delay(300)
        remoteResult = try {
            Result.success(searchAccounts(accountQuery))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Result.failure(failure)
        }
    }
    LaunchedEffect(query) { gridState.scrollToItem(0) }

    val people = remember(publications, query, remoteResult) {
        publications.matchingPeople(query, remoteResult?.getOrNull().orEmpty())
    }
    val matches = remember(publications, query) { publications.matchingPublications(query) }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text("Búsqueda") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Personas, clases y eventos") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 136.dp),
                state = gridState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Usuarios e instructores", style = MaterialTheme.typography.titleMedium)
                }
                if (people.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(if (query.isBlank()) people.take(12) else people) { person ->
                                val userId = person.userId
                                if (userId != null) {
                                    AssistChip(
                                        onClick = {
                                            keyboard?.hide()
                                            onPersonSelected(userId)
                                        },
                                        label = { Text(person.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        leadingIcon = { PersonAvatar(person) },
                                        modifier = Modifier.widthIn(max = 200.dp)
                                    )
                                } else {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.surfaceContainer
                                    ) {
                                        Text(
                                            person.name,
                                            modifier = Modifier.widthIn(max = 200.dp)
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                val peopleStatus = when {
                    accountQuery.isNotEmpty() && remoteResult == null -> "Buscando cuentas…"
                    remoteResult?.isFailure == true -> "No pudimos buscar cuentas. Puedes ver los perfiles e instructores de las publicaciones cargadas."
                    people.isEmpty() -> "No hay usuarios ni instructores para mostrar."
                    else -> null
                }
                if (peopleStatus != null) {
                    item(span = { GridItemSpan(maxLineSpan) }) { SearchStatus(peopleStatus) }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        if (query.isBlank()) "Publicaciones que te pueden interesar" else "Publicaciones",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(matches, key = { requireNotNull(it.id) }) { publication ->
                    DiscoveryPublicationCard(publication) {
                        keyboard?.hide()
                        onPublicationSelected(publication)
                    }
                }
                if (matches.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        when {
                            publicationsLoading -> CircularProgressIndicator()
                            publicationsError -> Column {
                                SearchStatus("No pudimos cargar las publicaciones.")
                                TextButton(onClick = onRetryPublications) { Text("Reintentar") }
                            }
                            else -> SearchStatus("No hay publicaciones que mostrar.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchStatus(message: String) {
    Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun PersonAvatar(person: DiscoveryPerson) {
    val imageUrl = remotePublicationImageUrl(person.imageUrl)
    if (imageUrl == null) {
        Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(18.dp))
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(22.dp).clip(CircleShape)
        )
    }
}

@Composable
private fun DiscoveryPublicationCard(publication: DanceClass, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        val imageUrl = remotePublicationImageUrl(publication.imageUrl)
        Surface(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f), color = MaterialTheme.colorScheme.surfaceContainer) {
            if (imageUrl == null) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Image, contentDescription = null)
                }
            } else {
                AsyncImage(model = imageUrl, contentDescription = null, contentScale = ContentScale.Crop)
            }
        }
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                publication.title?.takeIf { it.isNotBlank() } ?: "Publicación",
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (publication.isEvent) {
                    Icon(Icons.Outlined.Event, contentDescription = "Evento", modifier = Modifier.size(14.dp))
                }
                Text(
                    publication.cardDateLabel() ?: publication.discipline.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
