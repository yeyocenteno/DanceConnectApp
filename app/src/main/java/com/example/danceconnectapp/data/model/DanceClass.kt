package com.example.danceconnectapp.data.model

data class DanceClass(
    val id: String?,
    val title: String?, // Ahora es anulable
    val style: String?,
    val difficulty: String?,
    val date: String?,
    val imageUrl: String?,

    // 🔥 CAMPOS REQUERIDOS DEL PUBLICADOR (Usuario que creó la clase)
    val publisherId: String? = null, // 🔥 CAMBIO: Habilitar anulabilidad (String?)
    val publisherUsername: String? = null, // 🔥 CAMBIO: Habilitar anulabilidad (String?)
    val publisherImageUrl: String? = null, // URL de la imagen de perfil del publicador

    // --- CAMPOS DE DETALLE EXISTENTES ---
    val instructorName: String?,
    val description: String?,
    val spotifyPlaylistUrl: String?,
    val publishDate: String?,

    // 💡 CAMPOS ADICIONALES IMPORTANTES
    val time: String?,
    val location: String?,
    val address: String?,
    val capacity: Int?,
    val price: Double?,
    val currency: String?,

    // 🎨 DISCIPLINA, SUBDISCIPLINA Y HORARIO OPCIONAL
    val discipline: String? = null,
    val subdiscipline: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,

    val currentAttendees: Int? = 0,
    val isAvailable: Boolean? = true,
    val totalFavorites: Int? = 0,

    // 🎟️ TIPO DE PUBLICACIÓN (Clase vs. Evento/Show), GRATUIDAD Y FECHA DE EVENTO
    val postType: String = "class", // "class" | "event"
    val isFree: Boolean = false,
    val eventDate: String? = null,
)