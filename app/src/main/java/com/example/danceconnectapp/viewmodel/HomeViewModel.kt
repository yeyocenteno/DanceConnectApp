package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.FavoritesRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import android.util.Log
import com.example.danceconnectapp.ui.screens.UserProfile

internal data class EventFeed(
    val publications: List<DanceClass> = emptyList(),
    val onlyFree: Boolean = false,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
)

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

    internal var eventFeed by mutableStateOf(EventFeed())
        private set
    private var eventLoad: Job? = null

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
                }
                .onFailure {
                    Log.e("FAV_DEBUG", "No se pudieron cargar los favoritos.")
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
            error.value = null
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

    internal fun loadEvents(onlyFree: Boolean) {
        eventLoad?.cancel()
        val request = EventFeed(onlyFree = onlyFree)
        eventFeed = request
        eventLoad = viewModelScope.launch {
            val result = repository.getEvents(onlyFree)
            ensureActive()
            eventFeed = result.fold(
                onSuccess = { request.copy(publications = it, isLoading = false) },
                onFailure = { request.copy(isLoading = false, hasError = true) },
            )
        }
    }

    var isPublishing by mutableStateOf(false)
        private set

    fun createClass(
        newClass: DanceClass,
        onError: (String) -> Unit,
        onSuccess: (DanceClass) -> Unit,
    ) {
        if (isPublishing) return
        isPublishing = true
        viewModelScope.launch {
            val result = try {
                val publisherData = profileRepository.getCurrentPublisherData()
                val publisherId = publisherData["publisherId"]
                val publisherUsername = publisherData["publisherUsername"]
                if (publisherId.isNullOrEmpty() || publisherUsername.isNullOrEmpty()) {
                    onError("Faltan datos de autenticación para publicar.")
                    return@launch
                }
                repository.saveClass(newClass.copy(
                    publisherId = publisherId,
                    publisherUsername = publisherUsername,
                    publisherImageUrl = publisherData["publisherImageUrl"],
                ))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Result.failure(IllegalStateException("No se pudo completar la publicación. Intenta de nuevo."))
            } finally {
                isPublishing = false
            }

            result.onSuccess { published ->
                classes.removeAll { it.id == published.id }
                classes.add(0, published)
                loadClasses()
                onSuccess(published)
            }.onFailure { failure ->
                onError(failure.message ?: "No se pudo completar la publicación.")
            }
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
                    eventFeed = eventFeed.copy(publications = eventFeed.publications.filterNot { it.id == classId })
                    if (eventLoad?.isActive == true) loadEvents(eventFeed.onlyFree)

                    // 2. Eliminar de la lista de favoritos si estaba.
                    if (favoriteClassIds.value.contains(classId)) {
                        favoriteClassIds.value = favoriteClassIds.value - classId
                        updateFavoriteClasses()
                    }

                }
                .onFailure { e ->
                    error.value = "Error al borrar la clase: ${e.message}"
                    Log.e("DELETE_CLASS", "No se pudo borrar la clase.")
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
