package com.example.danceconnectapp.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.FavoritesRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.viewmodel.HomeViewModel

class HomeViewModelFactory(
    private val classRepository: ClassRepository,
    private val profileRepository: ProfileRepository, // Se mantiene para loadFavorites
    private val favoritesRepository: FavoritesRepository // 🔥 Nuevo repositorio
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos si la clase solicitada es HomeViewModel
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            // 🔥 PASAR LOS TRES REPOSITORIOS
            return HomeViewModel(classRepository, profileRepository, favoritesRepository) as T
        }
        // Si no es HomeViewModel, lanzamos error
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}