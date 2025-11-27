package com.example.danceconnectapp.ui.screens.classdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository

class ClassDetailViewModelFactory(
    private val classRepository: ClassRepository,
    private val profileRepository: ProfileRepository,
    private val classId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClassDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassDetailViewModel(classRepository, classId, profileRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}



