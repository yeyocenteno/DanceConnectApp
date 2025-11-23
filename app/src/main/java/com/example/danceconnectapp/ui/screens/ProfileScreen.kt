package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.danceconnectapp.viewmodel.ProfileViewModel

// =================================================================
// 1. CLASES DE DATOS (Necesarias aquí o como imports si están en 'data.model')
// Si están en data.model, reemplaza la definición con el import.
// Se mantienen aquí como en el código del usuario para ser autocontenido:
// =================================================================
data class UserProfile(
    val username: String,
    val bio: String,
    val profileImageUrl: String,
    val followerCount: Int,
    val followingCount: Int,
    val postCount: Int,
    val favoriteStyles: List<String>,
    val posts: List<Post>
)

data class Post(
    val id: Int,
    val imageUrl: String
)

enum class ClassCreationStep {
    SELECT_IMAGE,
    CROP_IMAGE,
    FILL_DETAILS
}


// =================================================================
// 2. COMPOSABLE PRINCIPAL (Conexión al ViewModel)
// =================================================================
@Composable
fun ProfileScreen(
    // 🔥 Ahora acepta el ViewModel inyectado desde AppNavigation 🔥
    viewModel: ProfileViewModel,
    onEditProfileClick: () -> Unit,
    onLogoutSuccess: () -> Unit // <--- Añade esto
) {
    // 1. Observar el estado del ViewModel
    // Usamos '=' porque el ViewModel expone directamente el valor mutableStateOf
    val profile = viewModel.profile
    val loading = viewModel.loading
    val error = viewModel.error

    // 2. Efecto para cargar los datos al iniciar la pantalla
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(
        topBar = {
            if (!loading && profile != null) {
                // Puedes agregar un TopAppBar si lo necesitas para acciones globales
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                loading -> {
                    // Muestra el spinner si está cargando
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                error != null -> {
                    // Muestra el error
                    ErrorMessage(message = error)
                }
                profile != null -> {
                    // Si el perfil se cargó, mostramos el contenido diseñado
                    ProfileContent(
                        profile = profile,
                        onEditProfileClick = onEditProfileClick,
                        onLogoutClick = {
                            // Aquí llamamos a la función de logout del ViewModel,
                            // pasando el callback de navegación
                            viewModel.logout(onSuccess = onLogoutSuccess)
                        }
                    )
                }
                else -> {
                    // Caso por defecto (ej. no se encuentra el perfil)
                    Text("Error: Perfil no disponible", modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}


// =================================================================
// 3. CONTENIDO PRINCIPAL (Tu diseño original)
// =================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    profile: UserProfile, // Recibe el objeto cargado
    onEditProfileClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    // Estado para el menú desplegable del nombre
    var showUserMenu by remember { mutableStateOf(false) }

    // Estado para el overlay de la foto
    var showEditOverlay by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // 1. NOMBRE DE USUARIO (ARRIBA, GRANDE Y CON MENÚ)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showUserMenu = true }
                    .padding(4.dp)
            ) {
                Text(
                    text = profile.username,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Opciones",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }

            // MENÚ DESPLEGABLE (Reservas / Favoritos)
            DropdownMenu(
                expanded = showUserMenu,
                onDismissRequest = { showUserMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Mis Reservas") },
                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    onClick = { showUserMenu = false /* TODO */ }
                )
                DropdownMenuItem(
                    text = { Text("Clases Favoritas") },
                    leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    onClick = { showUserMenu = false /* TODO */ }
                )
            }
        }

        // 2. FILA DE FOTO + ESTADÍSTICAS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 2.1 FOTO
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
                    .clickable {
                        // Lógica de doble click/toque para editar
                        if (showEditOverlay) {
                            onEditProfileClick()
                            showEditOverlay = false
                        } else {
                            showEditOverlay = true
                        }
                    }
            ) {
                Image(
                    painter = rememberAsyncImagePainter(profile.profileImageUrl),
                    contentDescription = "Foto de Perfil",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                if (showEditOverlay) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.6f))
                    )
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(20.dp))

            // 2.2 ESTADÍSTICAS
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatColumn(count = profile.postCount, label = "Posts")
                StatColumn(count = profile.followerCount, label = "Seguidores")
                StatColumn(count = profile.followingCount, label = "Seguidos")
            }

        }

        // 3. BIO Y ESTILOS
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = profile.bio,
                fontSize = 14.sp,
                color = Color.Gray,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = profile.favoriteStyles.joinToString(" • "),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Divider(thickness = 1.dp, color = Color(0xFFF0F0F0))

        // 4. FEED
        if (profile.posts.isEmpty()) {
            EmptyProfileMessage()
        } else {
            UserFeedGrid(posts = profile.posts)
        }
    }
}


// =================================================================
// 4. COMPONENTES AUXILIARES
// =================================================================

@Composable
fun StatColumn(count: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun UserFeedGrid(posts: List<Post>) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(posts) { post ->
            Image(
                painter = rememberAsyncImagePainter(post.imageUrl),
                contentDescription = "Publicación ${post.id}",
                modifier = Modifier
                    .aspectRatio(1f)
                    .clickable { /* Ver detalle del post */ }
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun EmptyProfileMessage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "¡Aún no hay publicaciones!",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Comparte tu primer video de baile.",
            fontSize = 14.sp,
            color = Color.LightGray
        )
    }
}

// =================================================================
// 5. PLACEHOLDERS DE ESTADO (Para que el código compile)
// =================================================================

@Composable
fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text("Cargando perfil...")
    }
}

@Composable
fun ErrorMessage(message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⚠️ Error de carga ⚠️",
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            color = Color.Gray
        )
    }
}

// ... (El Preview se puede mantener como estaba para verificar el diseño)
// @Preview(showBackground = true)
// @Composable
// fun ProfileScreenPreview() { ... }