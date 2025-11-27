package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.FavoritesRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import android.util.Log
import com.example.danceconnectapp.ui.screens.UserProfile

class HomeViewModel(
    private val repository: ClassRepository,
    private val profileRepository: ProfileRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    // 1. LISTA OBSERVABLE (La UI reacciona a cambios aquí)
    // Usamos mutableStateListOf para que Compose detecte adiciones/borrados automáticamente
    val classes = mutableStateListOf<DanceClass>()

    // Estados de carga
    var isLoading = androidx.compose.runtime.mutableStateOf(false)
    var error = androidx.compose.runtime.mutableStateOf<String?>(null)

    // 🔥 ESTADO DE FAVORITOS REMOTO
    var favoriteClassIds = mutableStateOf(setOf<String>())
        private set

    // 🔥 PERFIL DEL USUARIO
    var user = mutableStateOf<UserProfile?>(null)
        private set


    // 🔥 NUEVO ESTADO OBSERVABLE para la lista COMPLETA de clases favoritas
    val favoriteClassesList = mutableStateListOf<DanceClass>()

    init {
        // Cargar clases y favoritos al iniciar
        loadClasses()
        loadFavorites() // Se usará ProfileRepository aquí
    }

    // 🔥 Carga inicial de favoritos desde el backend (usa ProfileRepository)
    fun loadFavorites() {
        viewModelScope.launch {
            profileRepository.getBaseProfile()
                .onSuccess { userProfile ->
                    favoriteClassIds.value = userProfile.favorite_class_ids.toSet()
                    // 🔥 CRÍTICO: Recargar la lista visual de favoritos
                    updateFavoriteClasses()
                }
                .onFailure { e ->
                    error.value = "Error al cargar favoritos: ${e.message}"
                }
        }
    }


    // HomeViewModel.kt

// ... (inicio de toggleFavorite) ...

    fun toggleFavorite(classId: String) {
        viewModelScope.launch {

            // ... (Puntos de Checkpoint y Lógica de Actualización Optimista) ...

            val isCurrentlyFavorite = favoriteClassIds.value.contains(classId)

            // 1. Optimistic Update (Se mantiene, es bueno para la UX)
            if (isCurrentlyFavorite) {
                favoriteClassIds.value = favoriteClassIds.value - classId
            } else {
                favoriteClassIds.value = favoriteClassIds.value + classId
            }

            // 2. Llamada al Backend
            val result = if (isCurrentlyFavorite) {
                favoritesRepository.removeFavorite(classId)
            } else {
                favoritesRepository.addFavorite(classId)
            }

            // 3. Manejo de Éxito y Error Remoto
            result
                .onSuccess {
                    // 🔥🔥🔥 LÍNEA CRÍTICA A AÑADIR 🔥🔥🔥
                    // Si el backend responde OK, recargamos la lista maestra de IDs
                    loadFavorites()
                    Log.d("FAV_DEBUG", "✅ Éxito remoto. Recargando lista de favoritos.")
                }
                .onFailure { e ->
                    Log.e("FAV_DEBUG", "Fallo remoto. Revertiendo estado. Error: ${e.message}")
                    // Revertir el cambio local
                    if (isCurrentlyFavorite) {
                        favoriteClassIds.value = favoriteClassIds.value + classId
                    } else {
                        favoriteClassIds.value = favoriteClassIds.value - classId
                    }
                    error.value = "Error de conexión al guardar favorito: ${e.message}"
                }
        }
    }


    // Cargar todas las clases del backend
    fun loadClasses() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllClasses()
                .onSuccess { list ->
                    // 🔥🔥🔥 CAMBIO CLAVE: Filtrar clases con ID nulo o vacío 🔥🔥🔥
                    val validClasses = list.filter { danceClass ->
                        // isNullOrEmpty() es una función de extensión de Kotlin que verifica
                        // si la cadena es 'null' o si está vacía ("").
                        !danceClass.id.isNullOrEmpty()
                    }

                    val sortedList = validClasses.sortedWith( // <-- Aplicar ordenamiento a la lista filtrada
                        Comparator { a, b ->
                            // ... (Tu lógica de try-catch para obtener dateA y dateB como LocalDate? sigue igual,
                            // pero ahora se aplica sobre la lista ya limpia) ...

                            // NOTA: Como 'validClasses' ya garantiza que 'a.id' y 'b.id' no son nulos/vacíos,
                            // puedes estar más seguro en tu lógica si necesitaras usarlos aquí.

                            val dateA = try {
                                if (a.publishDate.isNullOrBlank()) null else LocalDate.parse(a.publishDate)
                            } catch (e: Exception) { null }

                            val dateB = try {
                                if (b.publishDate.isNullOrBlank()) null else LocalDate.parse(b.publishDate)
                            } catch (e: Exception) { null }

                            // ... (Tu lógica de comparación) ...
                            when {
                                // ... (Lógica de comparación) ...
                                dateA == null -> 1
                                dateB == null -> -1
                                else -> dateB.compareTo(dateA)
                            }
                        }
                    )

                    classes.clear()
                    classes.addAll(sortedList)
                    updateFavoriteClasses()
                }
                .onFailure { e ->
                    error.value = "Error al cargar: ${e.message}"
                }
            isLoading.value = false
        }
    }

    // Publicar nueva clase
    fun createClass(newClass: DanceClass, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null // Limpiar errores anteriores

            // --- 1. OBTENER TODOS LOS DATOS DEL PUBLICADOR ---
            val publisherData = profileRepository.getCurrentPublisherData()

            val publisherId = publisherData["publisherId"]
            val publisherUsername = publisherData["publisherUsername"]
            val publisherImageUrl = publisherData["publisherImageUrl"]

            // 💡 Ahora el chequeo es más seguro:
            if (publisherId.isNullOrEmpty() || publisherUsername.isNullOrEmpty()) {
                error.value = "Error: Faltan datos de autenticación para publicar."
                isLoading.value = false
                return@launch
            }

            // --- 2. ASIGNAR FECHA Y PUBLICADOR ---
            val today = LocalDate.now()
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val currentPublishDate = today.format(formatter)

            // 🔥 CORRECCIÓN CLAVE: Crear copia adjuntando TODOS los datos del publicador
            val classToSave = newClass.copy(
                publishDate = currentPublishDate,
                publisherId = publisherId!!, // ✅ Ahora está garantizado que no es nulo o vacío
                publisherUsername = publisherUsername!!, // ✅ Ahora está garantizado que no es nulo o vacío
                publisherImageUrl = publisherImageUrl // Ya es String? en el modelo, no necesita '!!'
            )

            repository.saveClass(classToSave) // Tu repo debe llamar al POST
                .onSuccess {
                    loadClasses()
                    onSuccess()
                }
                .onFailure { e ->
                    error.value = "Error al publicar: ${e.message}"
                }
            isLoading.value = false
        }
    }



// ... (init, loadClasses, loadFavorites) ...

    // 💡 Nuevo método para actualizar la lista filtrada
    fun updateFavoriteClasses() {
        // 1. Obtener todas las clases (la lista 'classes' que ya manejas)
        val allClasses = classes.toList()

        // 2. Obtener los IDs favoritos
        val favoriteIds = favoriteClassIds.value

        // 3. Filtrar y actualizar el estado
        val filteredList = allClasses.filter { danceClass ->
            // Solo incluye la clase si su ID está en el Set de favoritos
            danceClass.id in favoriteIds
        }

        favoriteClassesList.clear()
        favoriteClassesList.addAll(filteredList)
    }

}