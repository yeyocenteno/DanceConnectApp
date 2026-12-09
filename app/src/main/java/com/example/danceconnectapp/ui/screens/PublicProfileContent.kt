package com.example.danceconnectapp.ui.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.danceconnectapp.data.model.DanceClass // 🔥 ASUMIMOS IMPORT
import com.example.danceconnectapp.data.repository.ClassRepository // 🔥 ASUMIMOS IMPORT
import com.example.danceconnectapp.data.repository.ProfileRepository // 🔥 ASUMIMOS IMPORT
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel // 🔥 ASUMIMOS IMPORT
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModelFactory // 🔥 ASUMIMOS IMPORT

// 🔥 Definición de UserProfile (importado o definido localmente)
// Para que compile, asumimos que se define o se puede importar de PublicProfileScreen.kt o ProfileScreen.kt
// En este caso, lo referenciamos y usamos StatColumn, UserClassesGrid (auxiliares de ProfileScreen.kt)
// y ClassDetailContent (asumido como otro composable, como en ProfileScreen.kt)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileContent(
    profile: UserProfile,
    onToggleFollow: () -> Unit,
    // 🔥 NUEVOS PARÁMETROS REQUERIDOS PARA EL DETALLE DE CLASE
    navController: NavController,
    classRepository: ClassRepository,
    profileRepository: ProfileRepository,
    favoriteClassIds: Set<String>, // Para saber si es favorito
    onToggleFavorite: (String) -> Unit,
    onPublisherClick: (String) -> Unit,
    onDeleteClass: (String) -> Unit // Para navegar a otro perfil
) {
    // ESTADO PARA EL BOTTOM SHEET (Muestra el detalle de la clase)
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedClass by remember { mutableStateOf<DanceClass?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val userPosts = profile.posts ?: emptyList()
    val favoriteStyles = profile.favoriteStyles ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
    ) {

        // ... (Secciones 1, 2, 3, 4 - Encabezado, Foto/Stats, Bio, Botón Seguir) ...

        // =============== 1. HEADER: SOLO NOMBRE ==================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = profile.username ?: "Usuario",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // =============== 2. FOTO + STATS ==================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(profile.profileImageUrl),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(20.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // StatColumn debe estar definida en un archivo accesible, o copiada aquí.
                // Asumimos que StatColumn de ProfileScreen.kt es accesible.
                StatColumn(profile.postCount, "Posts")
                StatColumn(profile.followerCount, "Seguidores")
                StatColumn(profile.followingCount, "Seguidos")
            }
        }

        // =============== 3. BIO ==================
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = profile.bio.orEmpty().ifEmpty { "Sin biografía." },
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (favoriteStyles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = favoriteStyles.joinToString(" • "),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // =============== 4. BOTÓN SEGUIR ==================
        Button(
            onClick = onToggleFollow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (profile.isFollowing)
                    MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.primary,
                contentColor = if (profile.isFollowing) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(if (profile.isFollowing) "Siguiendo" else "Seguir")
        }

        Divider(modifier = Modifier.padding(top = 16.dp))

        // =============== 5. POSTS (GRID DE CLASES) ==================
        if (userPosts.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Aún no hay publicaciones", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            // UserClassesGrid debe estar definida en un archivo accesible.
            // Asumimos que UserClassesGrid de ProfileScreen.kt es accesible.
            UserClassesGrid(
                classes = userPosts,
                onClassClick = { clase ->
                    selectedClass = clase
                    showBottomSheet = true
                }
            )
        }
    }

    // 🔥 LÓGICA DEL BOTTOM SHEET (DETALLE DE CLASE)
    if (showBottomSheet && selectedClass != null) {
        selectedClass?.let { danceClass ->
            val classId = danceClass.id

            if (!classId.isNullOrEmpty()) {

                // ViewModel para el detalle
                val classDetailViewModel: ClassDetailViewModel = viewModel(
                    key = classId,
                    factory = ClassDetailViewModelFactory(
                        classRepository = classRepository,
                        classId = classId,
                        profileRepository = profileRepository,
                    )
                )

                // ModalBottomSheet
                ModalBottomSheet(
                    onDismissRequest = { showBottomSheet = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    // ClassDetailContent
                    // ClassDetailContent también debe estar disponible.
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
                            // Llama al callback que viene de la capa de navegación/ViewModel
                            onDeleteClass(classIdToDelete)
                            showBottomSheet = false // Cerrar el detalle después de la acción
                        }
                    )
                    Spacer(Modifier.height(32.dp))
                }
            } else {
                Log.e("PUBLIC_PROFILE", "DanceClass sin ID no puede abrir detalle")
            }
        }
    }
}