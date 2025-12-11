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

    var user = mutableStateOf<UserProfile?>(null)
        private set

    var favoriteClassIds = mutableStateOf<Set<String>>(emptySet())
        private set // El setter es privado, solo modificamos desde funciones del VM

    val favoriteClassesList = mutableStateListOf<DanceClass>()

    init {
        // Cargar clases y favoritos al iniciar
        loadClasses()
        loadFavorites() // Se usará ProfileRepository aquí
    }

    // ViewModel.kt (PublicProfileViewModel o ProfileViewModel)

    // 🔥 2. CARGA INICIAL
    fun loadFavorites() {
        viewModelScope.launch {
            profileRepository.getBaseProfile()
                .onSuccess { userProfile ->
                    val ids = userProfile.favorite_class_ids ?: emptyList()
                    favoriteClassIds.value = ids.toSet() // Actualiza el estado observable
                    updateFavoriteClasses() // Sincroniza la lista de objetos
                    Log.d("FAV_DEBUG", "Favoritos cargados: ${favoriteClassIds.value.size}")
                }
                .onFailure {
                    Log.e("FAV_DEBUG", "Error cargando favoritos: ${it.message}")
                }
        }
    }

    // 🔥 3. TOGGLE CON ACTUALIZACIÓN OPTIMISTA
    fun toggleFavorite(classId: String) {
        val currentSet = favoriteClassIds.value
        val isCurrentlyFavorite = currentSet.contains(classId)

        // A) Actualización Optimista INMEDIATA (La UI cambia al instante)
        if (isCurrentlyFavorite) {
            favoriteClassIds.value = currentSet - classId
        } else {
            favoriteClassIds.value = currentSet + classId
        }

        // Actualizamos la lista de objetos favoritos también para que FavoritesScreen reaccione
        updateFavoriteClasses()

        // B) Llamada al Backend en segundo plano
        viewModelScope.launch {
            val result = if (isCurrentlyFavorite) {
                favoritesRepository.removeFavorite(classId)
            } else {
                favoritesRepository.addFavorite(classId)
            }

            result.onSuccess {
                // Todo bien, no hacemos nada porque ya actualizamos visualmente
                Log.d("FAV_DEBUG", "Backend actualizado correctamente")
            }
                .onFailure {
                    // C) Si falla, REVERTIMOS el cambio (Rollback)
                    val rollbackSet = favoriteClassIds.value
                    if (isCurrentlyFavorite) {
                        // Si era favorito y falló borrar, lo volvemos a poner
                        favoriteClassIds.value = rollbackSet + classId
                    } else {
                        // Si no era y falló agregar, lo quitamos
                        favoriteClassIds.value = rollbackSet - classId
                    }
                    updateFavoriteClasses()
                    error.value = "Error de conexión: ${it.message}"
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

    // 🔥 4. FUNCIÓN PARA BORRAR UNA CLASE
    fun deleteClass(classId: String) {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            repository.deleteClass(classId) // Llama a la función del Repository (que llama a la API)
                .onSuccess {
                    // Borrado exitoso en el backend.
                    // 1. Eliminar de la lista observable localmente.
                    classes.removeAll { it.id == classId }

                    // 2. Eliminar de la lista de favoritos si estaba.
                    if (favoriteClassIds.value.contains(classId)) {
                        favoriteClassIds.value = favoriteClassIds.value - classId
                        updateFavoriteClasses()
                    }

                    Log.d("DELETE_CLASS", "Clase $classId eliminada correctamente.")
                }
                .onFailure { e ->
                    error.value = "Error al borrar la clase: ${e.message}"
                    Log.e("DELETE_CLASS", "Error al borrar clase $classId: ${e.message}")
                }
            isLoading.value = false
        }
    }

    fun updateFavoriteClasses() {
        val allClasses = classes.toList()
        val favoriteIds = favoriteClassIds.value

        // Filtramos las clases cuyo ID esté en el set de favoritos
        val filteredList = allClasses.filter { it.id in favoriteIds }

        favoriteClassesList.clear()
        favoriteClassesList.addAll(filteredList)
    }


}