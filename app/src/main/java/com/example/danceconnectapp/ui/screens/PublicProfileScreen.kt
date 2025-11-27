package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.viewmodel.PublicProfileViewModel
import com.example.danceconnectapp.viewmodel.PublicProfileViewModelFactory
import com.google.android.material.loadingindicator.LoadingIndicator

@Composable
fun PublicProfileScreen(
    userId: String,
    apiService: ApiService
) {
    val viewModel: PublicProfileViewModel = viewModel(
        factory = PublicProfileViewModelFactory(apiService)
    )

    LaunchedEffect(userId) {
        viewModel.loadUserProfile(userId)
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
        ErrorMessage(error)
    } else if (profile != null) {
        PublicProfileContent(
            profile = profile,
            onToggleFollow = { viewModel.toggleFollow(userId) }
        )
    }
}
