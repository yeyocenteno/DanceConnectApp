package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.danceconnectapp.ui.viewmodel.UserSearchViewModel // 🚨 ASUME este ViewModel
import com.example.danceconnectapp.ui.viewmodel.UserSearchViewModelFactory // 🚨 ASUME este Factory

// 🚨 Define un modelo de usuario simple para la lista si aún no existe
// Lo usaremos aquí hasta que definas UserProfile
data class SearchUser(
    val id: String,
    val username: String,
    val imageUrl: String? = null
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSearchScreen(
    onBackClick: () -> Unit,
    onUserSelected: (String) -> Unit, // Callback para navegar al perfil
    // Inyecta el ViewModel usando la Factory (la crearemos en el siguiente paso)
    viewModel: UserSearchViewModel = viewModel(factory = UserSearchViewModelFactory)
) {
    // Estados del ViewModel
    val users by viewModel.searchResults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buscar Usuarios", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // --- Campo de Búsqueda ---
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::setSearchQuery, // Llama al ViewModel para actualizar y buscar
                placeholder = { Text("Introduce @username", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )

            // --- Indicador de Carga ---
            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // --- Lista de Resultados ---
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
            ) {
                // Mensajes de estado
                if (!isLoading && users.isEmpty() && searchQuery.isNotBlank()) {
                    item {
                        /*Text(
                            text = "No se encontraron usuarios con el username: '$searchQuery'",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth(),
                            textAlign = Alignment.Center
                        )*/
                    }
                }

                // Lista de usuarios
                items(users) { user ->
                    UserSearchItem(
                        user = user,
                        onClick = { onUserSelected(user.id) } // Navega al perfil
                    )
                }
            }

            // --- Mensaje de Error ---
            if (error != null) {
                Text(
                    text = "Error al buscar: ${error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

// --- Componente para cada resultado de usuario ---
@Composable
fun UserSearchItem(user: SearchUser, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Imagen de Perfil
        AsyncImage(
            model = user.imageUrl,
            contentDescription = "Foto de perfil de ${user.username}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) // Fondo en caso de no tener imagen
        )
        Spacer(modifier = Modifier.width(16.dp))
        // Username
        Text(
            text = "@${user.username}",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.weight(1f))
        // Icono de navegación
        Icon(
            Icons.Filled.KeyboardArrowRight,
            contentDescription = "Ver perfil",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Divider(modifier = Modifier.padding(start = 64.dp), color = MaterialTheme.colorScheme.outlineVariant)
}