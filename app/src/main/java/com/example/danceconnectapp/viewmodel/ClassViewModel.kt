package com.example.danceconnectapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.danceconnectapp.ui.screens.DanceClass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ClassViewModel : ViewModel() {

    private val _danceClass = MutableStateFlow<DanceClass?>(null)
    val danceClass = _danceClass.asStateFlow()

    fun loadClass(classId: String) {
        // luego conectamos backend
        // _danceClass.value = repo.getClass(classId)
    }
}
