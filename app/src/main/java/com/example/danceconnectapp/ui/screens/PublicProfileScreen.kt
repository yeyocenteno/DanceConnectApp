package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController // 🔥 Importamos NavController
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.repository.ClassRepository // 🔥 Importamos ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository // 🔥 Importamos ProfileRepository
import com.example.danceconnectapp.viewmodel.PublicProfileViewModel
import com.example.danceconnectapp.viewmodel.PublicProfileViewModelFactory


@Composable
fun PublicProfileScreen(
    userId: String,
    apiService: ApiService,
    // 🔥 NUEVOS PARÁMETROS REQUERIDOS
    navController: NavController,
    classRepository: ClassRepository,
    profileRepository: ProfileRepository,
    favoriteClassIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onPublisherClick: (String) -> Unit,
    onDeleteClass: (String) -> Unit,
) {
    val viewModel: PublicProfileViewModel = viewModel(
        factory = PublicProfileViewModelFactory(apiService)
    )

    LaunchedEffect(userId) {
        // Asegúrate de que userId no sea vacío o nulo antes de buscar
        if (userId.isNotEmpty()) {
            viewModel.loadUserProfile(userId) // 👈 Esta función debe llamar al backend
        }
    }

    val profile = viewModel.profile
    val loading = viewModel.loading
    val error = viewModel.error

    if (loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (error != null) {
        // Asumiendo que ErrorMessage es accesible
        ErrorMessage(error)
    } else if (profile != null) {
        // 🔥 Pasando los nuevos parámetros al PublicProfileContent
        PublicProfileContent(
            profile = profile,
            onToggleFollow = { viewModel.toggleFollow(userId) },
            navController = navController,
            classRepository = classRepository,
            profileRepository = profileRepository,
            favoriteClassIds = favoriteClassIds,
            onToggleFavorite = onToggleFavorite,
            onPublisherClick = onPublisherClick,
            onDeleteClass = onDeleteClass
        )
    }
}