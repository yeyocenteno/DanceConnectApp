package com.example.danceconnectapp.ui.screens.classdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
class ClassDetailViewModel(
    private val classRepository: ClassRepository,
    private val classId: String,
    profileRepository: ProfileRepository
) : ViewModel() {

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId

    private val _danceClass = MutableStateFlow<DanceClass?>(null)
    val danceClass: StateFlow<DanceClass?> = _danceClass

    init {
        viewModelScope.launch {
            // 🔥 Llamar al repository correcto
            val result = classRepository.getClass(classId)
            _danceClass.value = result.getOrNull() // null si hubo error

            val id = profileRepository.getCurrentUserId()
            _currentUserId.value = id
        }
    }

    // ------------------ Estado de favorito ------------------
    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    fun toggleFavorite() {
        val danceClassId = _danceClass.value?.id ?: return
        viewModelScope.launch {
            try {
                if (_isFavorite.value) {
                    // Lógica para remover favorito
                    _isFavorite.value = false
                } else {
                    // Lógica para agregar favorito
                    _isFavorite.value = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ------------------ Datos del publicador ------------------
    val publisherId: String?
        get() = _danceClass.value?.publisherId

    val publisherUsername: String?
        get() = _danceClass.value?.publisherUsername

    val publisherImageUrl: String?
        get() = _danceClass.value?.publisherImageUrl
}
