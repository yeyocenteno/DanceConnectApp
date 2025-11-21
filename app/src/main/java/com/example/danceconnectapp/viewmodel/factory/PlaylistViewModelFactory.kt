package com.example.danceconnectapp.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.repository.PlaylistRepository
import com.example.danceconnectapp.viewmodel.PlaylistViewModel

class PlaylistViewModelFactory(
    private val repo: PlaylistRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlaylistViewModel::class.java)) {
            return PlaylistViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}