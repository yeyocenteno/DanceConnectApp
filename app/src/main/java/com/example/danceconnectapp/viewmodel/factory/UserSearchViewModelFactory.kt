package com.example.danceconnectapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.remote.ApiService // 🔥 Importa la interfaz principal
import com.example.danceconnectapp.data.repository.UserSearchRepositoryImpl
import com.example.danceconnectapp.ui.screens.SearchUser

// Importaciones restantes...

// 🚨 1. Interfaz del Repositorio (si no está ya en un archivo compartido)
interface UserSearchRepository { suspend fun searchUsersByUsername(query: String): List<SearchUser> }

// 🚨 2. Factory para crear el ViewModel (MODIFICADA)
object UserSearchViewModelFactory : ViewModelProvider.Factory {

    // 🔥 Obtiene la instancia del API Service principal
    // Asumimos que RetrofitClient.api ya es la instancia de ApiService,
    // si no, ajusta a cómo la obtienes (ej: RetrofitClient.api.create(ApiService::class.java))
    private val apiServiceInstance: ApiService by lazy {
        RetrofitClient.api // Usa tu instancia ya creada
    }

    // 🔥 Inicializa la implementación del repositorio con el servicio API principal
    private val repository: UserSearchRepositoryImpl by lazy {
        UserSearchRepositoryImpl(apiServiceInstance) // Pasa la instancia de ApiService
    }

    // DESPUÉS (Correcto)
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserSearchViewModel::class.java)) { // ✅ Correcto
            return UserSearchViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}