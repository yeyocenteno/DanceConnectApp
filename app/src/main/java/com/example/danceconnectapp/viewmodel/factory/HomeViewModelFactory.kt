package com.example.danceconnectapp.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.viewmodel.HomeViewModel

class HomeViewModelFactory(
    private val repo: ClassRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HomeViewModel(repo) as T
    }
}
