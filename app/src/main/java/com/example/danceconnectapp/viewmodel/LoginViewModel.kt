package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepo: AuthRepository
) : ViewModel() {

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun loginWithGoogle(idToken: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            loading = true
            error = null
            val result = authRepo.loginWithGoogle(idToken)
            result.onSuccess {
                onSuccess?.invoke()
            }.onFailure {
                error = it.message
            }
            loading = false
        }
    }

    fun logout(onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            authRepo.logout()
            onComplete?.invoke()
        }
    }
}
