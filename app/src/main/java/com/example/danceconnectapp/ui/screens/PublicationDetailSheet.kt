package com.example.danceconnectapp.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PublicationDetailSheet(
    publication: DanceClass,
    navController: NavController,
    classRepository: ClassRepository,
    profileRepository: ProfileRepository,
    isFavorite: Boolean,
    onClose: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPublisherClick: (String) -> Unit,
    onDeleteClass: (String) -> Unit
) {
    val classId = publication.id?.takeIf { it.isNotBlank() } ?: return
    val detailViewModel: ClassDetailViewModel = viewModel(
        key = "publication-detail-$classId",
        factory = ClassDetailViewModelFactory(
            classRepository = classRepository,
            profileRepository = profileRepository,
            classId = classId
        )
    )
    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        ClassDetailContent(
            classId = classId,
            danceClass = publication,
            navController = navController,
            viewModel = detailViewModel,
            onClose = onClose,
            isFavorite = isFavorite,
            onToggleFavorite = { onToggleFavorite(classId) },
            publisherId = publication.publisherId,
            publisherUsername = publication.publisherUsername,
            publisherImageUrl = publication.publisherImageUrl,
            onPublisherClick = onPublisherClick,
            onDeleteClass = onDeleteClass
        )
    }
}
