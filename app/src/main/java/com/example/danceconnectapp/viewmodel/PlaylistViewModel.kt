package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.model.Playlist
import com.example.danceconnectapp.data.repository.PlaylistRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar la lógica de la pantalla de Playlists,
 * incluyendo la búsqueda de listas de reproducción.
 */
class PlaylistViewModel(
    private val playlistRepo: PlaylistRepository
) : ViewModel() {

    // --- ESTADO EXPUESTO A LA UI (Compose) ---

    // La lista de resultados de la búsqueda
    var playlists by mutableStateOf<List<Playlist>>(emptyList())
        private set

    // El estado de carga (para mostrar un spinner)
    var loading by mutableStateOf(false)
        private set

    // El mensaje de error, si ocurre algo
    var error by mutableStateOf<String?>(null)
        private set

    // La consulta de búsqueda actual
    var currentQuery by mutableStateOf("")
        private set

    // Job para el Debounce (permite cancelar búsquedas rápidas)
    private var searchJob: Job? = null


    fun onQueryChanged(newQuery: String) {
        currentQuery = newQuery
        searchJob?.cancel()
        playlists = emptyList()
        error = null

        val query = newQuery.trim()
        loading = query.isNotEmpty()
        if (!loading) return

        searchJob = viewModelScope.launch {
            delay(500L)
            val result = playlistRepo.searchPlaylists(query)
            ensureActive()
            result.onSuccess { playlists = it }
                .onFailure { error = it.message ?: "No se pudo buscar en Spotify." }
            loading = false
        }
    }
}
