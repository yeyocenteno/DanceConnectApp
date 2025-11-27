package com.example.danceconnectapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.remote.ApiService

class PublicProfileViewModelFactory(
    private val api: ApiService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PublicProfileViewModel::class.java)) {
            return PublicProfileViewModel(api) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
