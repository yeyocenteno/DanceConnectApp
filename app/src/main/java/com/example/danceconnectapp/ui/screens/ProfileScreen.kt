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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
// Asumiendo que esta es la estructura que devuelve el backend en /classes/me
data class ClassPost(
    val id: String, // Usar String ya que el backend usa UUIDs
    val title: String,
    val style: String,
    val imageUrl: String, // La imagen de previsualización para el grid
    //val publisherId: String // ID del usuario que la publicó
    // Otros campos como difficulty, date, etc., pueden omitirse aquí si solo
    // se necesita el ID y la URL para la cuadrícula del perfil.
)

data class UserProfile(
    val id: String,
    val name: String?,
    val username: String?,
    val bio: String?,
    val profileImageUrl: String?,
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val postCount: Int = 0,
    val favoriteStyles: List<String> = emptyList(),
    // 💡 IMPORTANTE: Ahora 'posts' debe ser una lista de ClassPost
    val favorite_class_ids: List<String> = emptyList(),
    val isOwnProfile: Boolean = true, // Asumimos 'true' por defecto si es el propio
    val isFollowing: Boolean = false,
    val posts: List<ClassPost>?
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
    viewModel: ProfileViewModel,
    onEditProfileClick: () -> Unit,
    onLogoutSuccess: () -> Unit,
    onNavigateToFavorites: () -> Unit
) {
    // 1. Observar el estado del ViewModel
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
                        onLogoutClick = { viewModel.logout(onSuccess = onLogoutSuccess) },
                        onNavigateToFavorites = onNavigateToFavorites,
                        onToggleFollow = { viewModel.toggleFollow() } // <--- Conectamos aquí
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
    profile: UserProfile,
    onEditProfileClick: () -> Unit,
    onLogoutClick: () -> Unit, // Acción confirmada de logout
    onNavigateToFavorites: () -> Unit,
    onToggleFollow: () -> Unit
) {
    // Estado para el menú del nombre
    var showUserMenu by remember { mutableStateOf(false) }
    val userPosts = profile.posts ?: emptyList()
    // Estado para el diálogo de confirmación de logout
    var showLogoutDialog by remember { mutableStateOf(false) }

    // 🔥 ESTADO PARA EL BOTTOM SHEET
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedClass by remember { mutableStateOf<ClassPost?>(null) }


    // DIÁLOGO DE CONFIRMACIÓN DE LOGOUT
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar Sesión") },
            text = { Text("¿Estás seguro de que quieres salir de tu cuenta?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Cerrar Sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // =================================================================
        // 1. CABECERA: NOMBRE (IZQ) + LOGOUT (DER)
        // =================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween // Separa los elementos a los extremos
        ) {
            // -- IZQUIERDA: Nombre y Menú --
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showUserMenu = true }
                    .padding(4.dp)
            ) {
                Text(
                    text = profile.username ?: "Usuario Nuevo",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp, // Un poco más ajustado
                    color = Color.Black
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Opciones",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )

                // Menú Desplegable
                DropdownMenu(
                    expanded = showUserMenu,
                    onDismissRequest = { showUserMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Clases Favoritas") },
                        leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                        onClick = {
                            showUserMenu = false
                            onNavigateToFavorites()
                        }
                    )
                }
            }

            // -- DERECHA: Icono Logout (Solo si es mi perfil) --
            if (profile.isOwnProfile) {
                IconButton(onClick = { showLogoutDialog = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp, // O Icons.Default.ExitToApp
                        contentDescription = "Cerrar Sesión",
                        tint = Color.LightGray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // =================================================================
        // 2. FOTO + ESTADÍSTICAS
        // =================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto
            Image(
                painter = rememberAsyncImagePainter(profile.profileImageUrl),
                contentDescription = "Foto de Perfil",
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(20.dp))

            // Estadísticas
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatColumn(count = profile.postCount, label = "Posts")
                StatColumn(count = profile.followerCount, label = "Seguidores")
                StatColumn(count = profile.followingCount, label = "Seguidos")
            }
        }

        // =================================================================
        // 3. BIO Y ESTILOS
        // =================================================================
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                // .orEmpty() convierte 'null' en una cadena vacía ""
                text = profile.bio.orEmpty().ifEmpty { "Sin biografía." },
                fontSize = 14.sp,
                color = Color.Black,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (profile.favoriteStyles.isNotEmpty()) {
                Text(
                    text = profile.favoriteStyles.joinToString(" • "),
                    fontSize = 13.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // =================================================================
        // 4. BOTÓN DE ACCIÓN (Editar o Seguir)
        // =================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (profile.isOwnProfile) {
                // Botón EDITAR PERFIL (Estilo Outline, discreto pero visible)
                OutlinedButton(
                    onClick = onEditProfileClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
                ) {
                    Text("Editar perfil", fontWeight = FontWeight.SemiBold)
                }
            } else {
                // Botón SEGUIR / DEJAr DE SEGUIR
                Button(
                    onClick = onToggleFollow,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (profile.isFollowing) Color(0xFFE0E0E0) else MaterialTheme.colorScheme.primary,
                        contentColor = if (profile.isFollowing) Color.Black else Color.White
                    )
                ) {
                    Text(
                        text = if (profile.isFollowing) "Siguiendo" else "Seguir",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Mensaje opcional debajo del botón si lo deseas, o espacio
        Spacer(modifier = Modifier.height(8.dp))

        Divider(thickness = 1.dp, color = Color(0xFFF0F0F0))

        // =================================================================
        // 5. GRID DE CLASES (FEED)
        // =================================================================
        if (userPosts.isEmpty()) {
            EmptyClassesMessage()
        } else {
            // 2. Soluciona el Error 349 (Argument type mismatch):
            // Ahora pasas 'userPosts', que es de tipo List<ClassPost> (no anulable).
            UserClassesGrid(
                classes = userPosts,
                onClassClick = { clase ->
                    selectedClass = clase
                    showBottomSheet = true
                }
            )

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
// =================================================================
// 4. COMPONENTES AUXILIARES
// =================================================================
@Composable
fun UserClassesGrid(classes: List<ClassPost>,
                    onClassClick: (ClassPost) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // 🔥 CORRECCIÓN 3: Renombrar 'post' a 'clase' o 'classPost' para claridad
        items(classes) { clase ->
            Image(
                painter = rememberAsyncImagePainter(clase.imageUrl), // Usa 'clase.imageUrl'
                contentDescription = "Clase Publicada ${clase.id}", // Usa 'clase.id'
                modifier = Modifier
                    .aspectRatio(1f)
                    .clickable { onClassClick(clase) }
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
        }
    }

}

// =================================================================
// 4. COMPONENTES AUXILIARES
// =================================================================

@Composable
fun EmptyClassesMessage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "¡Aún no hay Clases publicadas!", // <-- Texto actualizado
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Crea tu primera clase y haz que el mundo baile.", // <-- Texto actualizado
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