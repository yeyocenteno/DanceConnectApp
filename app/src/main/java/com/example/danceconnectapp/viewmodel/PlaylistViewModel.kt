package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.PlaylistRepository
import kotlinx.coroutines.launch

class PlaylistViewModel(
    private val playlistRepo: PlaylistRepository
) : ViewModel() {

    var playlists by mutableStateOf<List<PlaylistViewModel>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun search(query: String) {
        viewModelScope.launch {
            loading = true
            error = null
            playlistRepo.searchPlaylists(query).onSuccess { list ->
                playlists = list
            }.onFailure {
                error = it.message
            }
            loading = false
        }
    }
}
