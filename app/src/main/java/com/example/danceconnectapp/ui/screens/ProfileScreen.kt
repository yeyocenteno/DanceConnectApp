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
import kotlin.collections.List

// 1. CLASES DE DATOS (Sin cambios)
data class UserProfile(
    val username: String,
    val bio: String,
    val profileImageUrl: String,
    val followerCount: Int,
    val followingCount: Int,
    val postCount: Int,
    val favoriteStyles: List<String>,
    val posts: List<Post>
) {
    // ESTE ES EL CAMBIO CLAVE: Función para crear un perfil por defecto/vacio
    companion object {
        fun empty() = UserProfile(
            username = "Cargando...", // Nombre temporal
            bio = "",
            profileImageUrl = "",
            followerCount = 0,
            followingCount = 0,
            postCount = 0,
            favoriteStyles = emptyList(),
            posts = emptyList()
        )
    }
}

data class Post(
    val id: Int,
    val imageUrl: String
)

// Define los pasos del flujo
enum class ClassCreationStep {
    SELECT_IMAGE,
    CROP_IMAGE, // Simulación de la pantalla de recorte
    FILL_DETAILS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    onEditProfileClick: () -> Unit
) {
    // Estado para el menú desplegable del nombre
    var showUserMenu by remember { mutableStateOf(false) }

    // Estado para el overlay de la foto (el que hicimos antes)
    var showEditOverlay by remember { mutableStateOf(false) }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {

            // =================================================================
            // 1. NOMBRE DE USUARIO (ARRIBA, GRANDE Y CON MENÚ)
            // =================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showUserMenu = true } // Al hacer clic, abre menú
                        .padding(4.dp) // Un poco de padding para el efecto click
                ) {
                    Text(
                        text = profile.username,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp, // Más grande
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    // Icono pequeño para indicar que es clickeable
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
                        onClick = {
                            showUserMenu = false
                            // TODO: Navegar a pantalla de Reservas
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Clases Favoritas") },
                        leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                        onClick = {
                            showUserMenu = false
                            // TODO: Navegar a pantalla de Favoritos
                        }
                    )
                }
            }

            // =================================================================
            // 2. FILA DE FOTO + ESTADÍSTICAS
            // =================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // 2.1 FOTO (Con lógica de doble click para editar)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                        .clickable {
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

                // 2.2 ESTADÍSTICAS (Ya sin el nombre, solo números)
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

            // =================================================================
            // 3. BIO Y ESTILOS (Debajo de la fila de foto/stats)
            // =================================================================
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

            // --- 4. FEED ---
            if (profile.posts.isEmpty()) {
                EmptyProfileMessage()
            } else {
                UserFeedGrid(posts = profile.posts)
            }
        }
    }
}

// Composable auxiliar para las estadísticas (ligeramente ajustado para caber mejor)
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
            fontSize = 12.sp, // Letra un poco más pequeña para que quepa
            color = Color.Gray
        )
    }
}

// Composable para el Feed (Grid) - Sin cambios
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
                    .background(Color.LightGray), // Fondo placeholder
                contentScale = ContentScale.Crop
            )
        }
    }
}

// Composable para perfil vacío - Sin cambios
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

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    val samplePosts = listOf(
        Post(1, "https://picsum.photos/id/10/300/300"),
        Post(2, "https://picsum.photos/id/20/300/400"),
        Post(3, "https://picsum.photos/id/30/400/300")
    )

    val sampleProfile = UserProfile(
        username = "Bailarín_Pro",
        bio = "Amante del ritmo y el movimiento. Clases todos los viernes. 💃🕺",
        profileImageUrl = "https://picsum.photos/id/64/200/200",
        followerCount = 1245,
        followingCount = 150,
        postCount = 3,
        favoriteStyles = listOf("Salsa", "Bachata", "Jazz"),
        posts = samplePosts
    )

    ProfileScreen(profile = sampleProfile, onEditProfileClick = {})
}