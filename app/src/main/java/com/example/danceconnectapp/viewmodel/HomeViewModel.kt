package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.ui.screens.DanceClass
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ClassRepository
) : ViewModel() {

    // 1. LISTA OBSERVABLE (La UI reacciona a cambios aquí)
    // Usamos mutableStateListOf para que Compose detecte adiciones/borrados automáticamente
    val classes = mutableStateListOf<DanceClass>()

    // Estados de carga
    var isLoading = androidx.compose.runtime.mutableStateOf(false)
    var error = androidx.compose.runtime.mutableStateOf<String?>(null)

    init {
        loadClasses()
    }

    // Cargar todas las clases del backend
    fun loadClasses() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllClasses()
                .onSuccess { list ->
                    classes.clear()
                    classes.addAll(list)
                }
                .onFailure { e ->
                    error.value = "Error al cargar: ${e.message}"
                }
            isLoading.value = false
        }
    }

    // Publicar nueva clase
    fun createClass(newClass: DanceClass, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            repository.saveClass(newClass) // Tu repo debe llamar al POST
                .onSuccess {
                    // Si el backend guardó ok, recargamos la lista para ver la nueva clase
                    loadClasses()
                    onSuccess()
                }
                .onFailure { e ->
                    error.value = "Error al publicar: ${e.message}"
                }
            isLoading.value = false
        }
    }
}