package com.example.danceconnectapp.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.viewmodel.HomeViewModel

class HomeViewModelFactory(
    private val repository: ClassRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos si la clase solicitada es HomeViewModel
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            // Creamos la instancia pasando el repositorio
            return HomeViewModel(repository) as T
        }
        // Si no es HomeViewModel, lanzamos error
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}