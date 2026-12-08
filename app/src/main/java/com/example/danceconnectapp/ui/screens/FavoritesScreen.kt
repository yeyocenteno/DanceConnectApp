package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModelFactory

// =================================================================
// 3. NUEVA PANTALLA: CLASES FAVORITAS
// =================================================================

// 💡 Nota: Asegúrate de tener disponible la definición de DanceClass (la versión completa)
// Si no está disponible en este archivo, debes importarla o definirla.

@Composable
fun FavoritesScreen(
    favoriteClasses: List<DanceClass>,
    onBackClick: () -> Unit,
    onClassClick: (DanceClass) -> Unit, // Lo puedes dejar, pero ahora lo usamos internamente
    navController: NavController,
    favoriteClassIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onDeleteClass: (String) -> Unit,
    classRepository: ClassRepository,
    profileRepository: ProfileRepository
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedClass by remember { mutableStateOf<DanceClass?>(null) }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clases Favoritas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->

        if (favoriteClasses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "¡Aún no tienes clases favoritas!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 18.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favoriteClasses) { danceClass ->
                    FavoriteClassCard(
                        danceClass = danceClass,
                        onClick = {
                            selectedClass = danceClass
                            showBottomSheet = true
                        }
                    )
                }
            }
        }

        // --- MODAL BOTTOM SHEET DE DETALLE DE CLASE ---
        if (showBottomSheet && selectedClass != null) {

            val factory = ClassDetailViewModelFactory(
                classRepository = classRepository,
                profileRepository = profileRepository, // 🔥 nuevo
                classId = selectedClass!!.id!!       // ⚠️ sigue usando !! porque ya chequeaste que no es null
            )
            val classDetailViewModel: ClassDetailViewModel = viewModel(factory = factory)




            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                ClassDetailContent(
                    classId = selectedClass!!.id!!,
                    danceClass = selectedClass!!,
                    navController = navController,
                    viewModel = classDetailViewModel,
                    onClose = { showBottomSheet = false },
                    isFavorite = favoriteClassIds.contains(selectedClass!!.id),
                    onToggleFavorite = {
                        val id = selectedClass!!.id
                        if (id != null) onToggleFavorite(id)
                    },
                    publisherId = selectedClass!!.publisherId,
                    publisherUsername = selectedClass!!.publisherUsername,
                    publisherImageUrl = selectedClass!!.publisherImageUrl,
                    onPublisherClick = { id -> navController.navigate("public_profile/$id") },
                    onDeleteClass = { id ->
                        onDeleteClass(id) // Llama al callback recibido (del VM)
                        showBottomSheet = false // Cierra el detalle tras el borrado
                    }
                )
            }
        }

    }
}


// =================================================================
// 4. COMPONENTE AUXILIAR PARA LA TARJETA DE FAVORITOS
// =================================================================

@Composable
fun FavoriteClassCard(danceClass: DanceClass, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            // Imagen de la clase
            PublicationImage(
                imageUrl = danceClass.imageUrl,
                contentDescription = danceClass.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentScale = ContentScale.Crop
            )

            // Contenido de texto
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = danceClass.title ?: "Sin título", // Usamos el operador Elvis
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Favorito",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${danceClass.style} (${danceClass.difficulty})",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}