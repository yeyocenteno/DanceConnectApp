package com.example.danceconnect.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.remote.RetrofitClient

import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.danceconnectapp.ui.screens.DanceClass

class MainViewModel : ViewModel() {
    var danceClasses by mutableStateOf<List<DanceClass>>(emptyList())
        private set

    init {
        // Aquí podrías simular datos o llamar a repository
        danceClasses = listOf(
            DanceClass("Hip-Hop", "Hip-Hop", "Avanzado","https://placekitten.com/200/200"),
            DanceClass("Salsa", "Salsa", "Intermedio","https://placekitten.com/201/200")
        )
    }
}

