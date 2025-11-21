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


    // --- LÓGICA DE BÚSQUEDA ---

    /**
     * Inicia una búsqueda con 'debounce' (retraso) para evitar sobrecargar
     * el backend con cada pulsación de tecla.
     */
    fun onQueryChanged(newQuery: String) {
        currentQuery = newQuery

        // 1. Cancela cualquier búsqueda anterior que aún no haya comenzado
        searchJob?.cancel()

        // 2. Si la consulta está vacía, limpia resultados y detén la función
        if (newQuery.isBlank()) {
            playlists = emptyList()
            return
        }

        // 3. Inicia una nueva corrutina con un pequeño retraso (debounce)
        searchJob = viewModelScope.launch {
            delay(500L) // Espera 500ms para ver si el usuario sigue escribiendo

            // Si el job no fue cancelado, realiza la búsqueda
            searchPlaylists(newQuery)
        }
    }

    /**
     * Realiza la llamada real al repositorio.
     */
    private fun searchPlaylists(query: String) {
        // Ejecutamos la búsqueda en el viewModelScope
        viewModelScope.launch {
            loading = true
            error = null

            val result = playlistRepo.searchPlaylists(query)

            result.onSuccess { list ->
                playlists = list // Actualiza la lista de la UI
                error = null
            }.onFailure { ex ->
                playlists = emptyList()
                error = ex.message ?: "Error desconocido al buscar playlists."
            }

            loading = false
        }
    }
}