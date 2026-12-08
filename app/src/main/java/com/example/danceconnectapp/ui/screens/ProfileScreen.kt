package com.example.danceconnectapp.ui.screens

import android.util.Log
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModelFactory
import com.example.danceconnectapp.viewmodel.ProfileViewModel

// =================================================================
// 1. CLASES DE DATOS (Necesarias aquí o como imports si están en 'data.model')
// Si están en data.model, reemplaza la definición con el import.
// Se mantienen aquí como en el código del usuario para ser autocontenido:
// =================================================================
// Asumiendo que esta es la estructura que devuelve el backend en /classes/me

data class UserProfile(
    val id: String,
    val name: String?,
    val username: String?,
    val bio: String? = null,
    val profileImageUrl: String?,
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val postCount: Int = 0,
    val favoriteStyles: List<String>? = emptyList(),
    val favorite_class_ids: List<String>? = emptyList(),
    val isFollowing: Boolean = false,
    val posts: List<DanceClass>? = emptyList(),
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
    isGuest: Boolean = false,
    onRequireLogin: () -> Unit = {},
    onEditProfileClick: () -> Unit,
    onLogoutSuccess: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    // 🔥 NUEVOS PARÁMETROS REQUERIDOS
    navController: NavController,
    classRepository: ClassRepository,
    profileRepository: ProfileRepository,
    favoriteClassIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onPublisherClick: (String) -> Unit,
    onDeleteClass: (String) -> Unit // Para navegar desde el detalle
) {
    if (isGuest) {
        Scaffold(containerColor = MaterialTheme.colorScheme.surface) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Modo Invitado",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Inicia sesión o crea una cuenta para ver y editar tu perfil, administrar favoritos y publicar clases o eventos.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onRequireLogin,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Iniciar sesión / Crear cuenta")
                }
            }
        }
        return
    }

    // 1. Observar el estado del ViewModel
    val profile = viewModel.profile
    val loading = viewModel.loading
    val error = viewModel.error

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(
        topBar = {
            if (!loading && profile != null) {
                // TopAppBar opcional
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
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                error != null -> {
                    ErrorMessage(message = error!!)
                }
                profile != null -> {
                    ProfileContent(
                        profile = profile!!,
                        onEditProfileClick = onEditProfileClick,
                        onLogoutClick = { viewModel.logout(onSuccess = onLogoutSuccess) },
                        onNavigateToFavorites = onNavigateToFavorites,
                        onToggleFollow = { viewModel.toggleFollow() },
                        // 🔥 PASANDO DEPENDENCIAS AL CONTENIDO
                        navController = navController,
                        classRepository = classRepository,
                        profileRepository = profileRepository,
                        favoriteClassIds = favoriteClassIds,
                        onToggleFavorite = onToggleFavorite,
                        onPublisherClick = onPublisherClick,
                        onDeleteClass = onDeleteClass
                    )
                }
                else -> {
                    Text("Error: Perfil no disponible", modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}


// =================================================================
// 3. CONTENIDO PRINCIPAL (Incluye el ModalBottomSheet)
// =================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    profile: UserProfile,
    onEditProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onToggleFollow: () -> Unit,
    // 🔥 NUEVOS PARÁMETROS REQUERIDOS
    navController: NavController,
    classRepository: ClassRepository,
    profileRepository: ProfileRepository,
    favoriteClassIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onPublisherClick: (String) -> Unit,
    onDeleteClass: (String) -> Unit
) {
    var showUserMenu by remember { mutableStateOf(false) }
    val userPosts = profile.posts ?: emptyList()
    var showLogoutDialog by remember { mutableStateOf(false) }

    // 🔥 ESTADO PARA EL BOTTOM SHEET (CRÍTICO)
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedClass by remember { mutableStateOf<DanceClass?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)


    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = onLogoutClick, // Usa el callback que viene del Navigation
            onDismiss = { showLogoutDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {

        // =================================================================
        // 1. CABECERA: NOMBRE (IZQ) + LOGOUT (DER)
        // =================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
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
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Opciones",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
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
            IconButton(onClick = { showLogoutDialog = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Cerrar Sesión",
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(28.dp)
                )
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
            Image(
                painter = rememberAsyncImagePainter(profile.profileImageUrl),
                contentDescription = "Foto de Perfil",
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(20.dp))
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
                text = profile.bio.orEmpty().ifEmpty { "Sin biografía." },
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (!profile.favoriteStyles.isNullOrEmpty()) {
                Text(
                    text = profile.favoriteStyles?.joinToString(" • ") ?: "",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        // =================================================================
        // 4. BOTÓN DE ACCIÓN
        // =================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedButton(
                onClick = onEditProfileClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Text("Editar perfil", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceContainer)

        // =================================================================
        // 5. GRID DE CLASES (FEED)
        // =================================================================
        if (userPosts.isEmpty()) {
            EmptyClassesMessage()
        } else {
            UserClassesGrid(
                classes = userPosts,
                onClassClick = { clase ->
                    selectedClass = clase
                    showBottomSheet = true
                }
            )
        }
    }

    // 🔥 CÓDIGO CRÍTICO: Muestra el ModalBottomSheet al hacer click en una clase
    if (showBottomSheet && selectedClass != null) {
        selectedClass?.let { danceClass ->
            val classId = danceClass.id

            // ✅ CORRECCIÓN DE SEGURIDAD: Chequear si el ID NO es nulo ni vacío
            if (!classId.isNullOrEmpty()) {

                // Usamos el ID (no nulo) para el ViewModel
                val classDetailViewModel: ClassDetailViewModel = viewModel(
                    key = classId,
                    factory = ClassDetailViewModelFactory(
                        classRepository = classRepository,
                        classId = classId, // Usamos la String no nula
                        profileRepository = profileRepository,
                    )
                )

                // 2. ModalBottomSheet
                ModalBottomSheet(
                    onDismissRequest = { showBottomSheet = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    ClassDetailContent(
                        classId = classId,
                        danceClass = danceClass,
                        navController = navController,
                        viewModel = classDetailViewModel,
                        onClose = { showBottomSheet = false },
                        isFavorite = favoriteClassIds.contains(classId),
                        onToggleFavorite = {
                            onToggleFavorite(classId)
                        },
                        publisherId = danceClass.publisherId ?: "",
                        publisherUsername = danceClass.publisherUsername ?: "",
                        publisherImageUrl = danceClass.publisherImageUrl,
                        onPublisherClick = onPublisherClick,
                        onDeleteClass = { classIdToDelete ->
                            onDeleteClass(classIdToDelete)
                            showBottomSheet = false
                        }
                    )
                    Spacer(Modifier.height(32.dp))
                }
            } else {
                Log.e("PROFILE_SCREEN", "DanceClass sin ID no puede abrir detalle")
            }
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
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ⭐️ UserClassesGrid
@Composable
fun UserClassesGrid(
    classes: List<DanceClass>,
    onClassClick: (DanceClass) -> Unit
) {
    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(
            items = classes,
            key = { it.id ?: it.title ?: "id_desconocido" }
        ) { clase ->
            PublicationImage(
                imageUrl = clase.imageUrl,
                contentDescription = "Clase: ${clase.title ?: "Sin nombre"}",
                modifier = Modifier
                    .aspectRatio(1f)
                    .clickable { onClassClick(clase) },
                contentScale = ContentScale.Crop
            )
        }
    }
}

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
            text = "¡Aún no hay Clases publicadas!",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Crea tu primera clase y haz que el mundo baile.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

// =================================================================
// 5. PLACEHOLDERS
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LogoutConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "¿Cerrar Sesión?",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = "¿Estás seguro de que quieres cerrar tu sesión actual?",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Sí, Cerrar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    "Cancelar",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp)
    )
}