// Archivo: SetupViewModel.kt

package com.example.danceconnectapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SetupViewModel(
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _setupError = MutableStateFlow<String?>(null)
    val setupError: StateFlow<String?> = _setupError

    /**
     * Llama al repositorio para guardar el username y los estilos.
     */
    fun completeSetup(username: String, favoriteStyles: List<String>, onSuccess: () -> Unit) {
        val cleanStyles = favoriteStyles.map { it.trim() }.filter { it.isNotEmpty() }.take(2)
        if (username.isBlank() || cleanStyles.isEmpty()) {
            _setupError.value = "Elige un nombre de usuario y al menos 1 disciplina (máximo 2)."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _setupError.value = null

            val success = authRepo.completeInitialSetup(username, cleanStyles)

            if (success) {
                onSuccess()
            } else {
                // Si la función completeInitialSetup no devuelve el mensaje de error completo
                _setupError.value = "Falló al guardar la configuración. Intenta de nuevo."
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _setupError.value = null
    }
}