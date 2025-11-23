package com.example.danceconnectapp.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.viewmodel.ClassViewModel

class ClassViewModelFactory(
    private val repo: ClassRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Aseguramos que solo creamos ClassViewModel
        if (modelClass.isAssignableFrom(ClassViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}