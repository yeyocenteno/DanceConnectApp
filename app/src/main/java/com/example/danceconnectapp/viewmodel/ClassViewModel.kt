package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.ui.screens.DanceClass
import kotlinx.coroutines.launch

class ClassViewModel(
    private val classRepo: ClassRepository
) : ViewModel() {

    // 🔥 Estado de la clase individual (se carga en loadClass)
    var danceClass by mutableStateOf<DanceClass?>(null)
        private set

    // 🔥 Estado de la interfaz de usuario
    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    /**
     * Carga los detalles de una clase específica desde el backend.
     */
    fun loadClass(classId: String) {
        // Solo cargar si no estamos cargando ya
        if (loading) return

        viewModelScope.launch {
            loading = true
            error = null

            classRepo.getClass(classId)
                .onSuccess { classResult ->
                    danceClass = classResult
                }
                .onFailure { e ->
                    error = "Error al cargar la clase: ${e.message}"
                }

            loading = false
        }
    }

    // Opcional: Podrías añadir funciones para unirse, dejar un comentario, etc.
}