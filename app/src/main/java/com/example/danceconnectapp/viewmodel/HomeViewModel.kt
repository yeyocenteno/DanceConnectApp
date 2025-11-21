package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.ui.screens.DanceClass
import kotlinx.coroutines.launch

class HomeViewModel(
    private val classRepo: ClassRepository
) : ViewModel() {

    var classes by mutableStateOf<List<DanceClass>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    init {
        loadClasses()
    }

    fun loadClasses() {
        viewModelScope.launch {
            loading = true
            error = null
            val result = classRepo.getAllClasses()
            result.onSuccess { list ->
                classes = list
            }.onFailure { ex ->
                error = ex.message ?: "Error cargando clases"
            }
            loading = false
        }
    }

    fun addClass(newClass: DanceClass, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            loading = true
            val result = classRepo.saveClass(newClass)
            result.onSuccess {
                // refrescar lista (puedes optimizar insertando localmente)
                loadClasses()
                onComplete?.invoke()
            }.onFailure {
                error = it.message
            }
            loading = false
        }
    }
}
