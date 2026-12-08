package com.example.danceconnectapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.ui.screens.SearchUser // Importa el modelo
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class UserSearchViewModel(
    private val repository: UserSearchRepository // ⬅️ Repositorio inyectado por la Factory
) : ViewModel() {

    // 1. ESTADOS EXPUESTOS A LA UI (StateFlows)

    // Consulta actual de la caja de búsqueda
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Resultados de la búsqueda para mostrar en la lista
    private val _searchResults = MutableStateFlow<List<SearchUser>>(emptyList())
    val searchResults: StateFlow<List<SearchUser>> = _searchResults.asStateFlow()

    // Estado de carga para mostrar el ProgressBar
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Mensaje de error, si ocurre alguno
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var searchJob: Job? = null

    init {
        // 2. LÓGICA DE DEBOUNCE
        _searchQuery
            .debounce(300) // Espera 300ms de inactividad
            .onEach { query ->
                // Solo busca si el query no está vacío
                if (query.isNotBlank()) {
                    searchUsers(query)
                } else {
                    // Si el query está vacío, limpia los resultados
                    _searchResults.value = emptyList()
                }
            }
            .launchIn(viewModelScope)
    }

    /**
     * Actualiza la consulta de búsqueda y dispara el debounce.
     */
    fun setSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery.trim()
    }

    /**
     * Llama al repositorio para buscar usuarios en el backend.
     */
    private fun searchUsers(query: String) {
        searchJob?.cancel() // Cancela cualquier búsqueda anterior

        // Se necesita un mínimo de caracteres (ej: 3)
        // if (query.length < 3) return

        searchJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // 3. LLAMADA AL REPOSITORIO
                val results = repository.searchUsersByUsername(query)
                _searchResults.value = results
            } catch (_: Exception) {
                Log.e("UserSearchVM", "No se pudo completar la búsqueda de usuarios.")
                _error.value = "Fallo al buscar usuarios. Intenta más tarde."
                _searchResults.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}