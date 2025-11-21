package com.example.danceconnectapp.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.repository.PlaylistRepository
import com.example.danceconnectapp.viewmodel.PlaylistViewModel

class PlaylistViewModelFactory(
    private val repo: PlaylistRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PlaylistViewModel(repo) as T
    }
}
