package com.example.danceconnectapp.data.model

data class DanceClass(
    val id: String? = null,
    val title: String? = null,
    val style: String? = null,
    val difficulty: String? = null,
    val date: String? = null,
    val imageUrl: String? = null,

    // 🔥 CAMPOS REQUERIDOS DEL PUBLICADOR (Usuario que creó la clase)
    val publisherId: String? = null, // 🔥 CAMBIO: Habilitar anulabilidad (String?)
    val publisherUsername: String? = null, // 🔥 CAMBIO: Habilitar anulabilidad (String?)
    val publisherImageUrl: String? = null, // URL de la imagen de perfil del publicador

    // --- CAMPOS DE DETALLE EXISTENTES ---
    val instructorName: String? = null,
    val description: String? = null,
    val spotifyPlaylistUrl: String? = null,
    val publishDate: String? = null,

    // 💡 CAMPOS ADICIONALES IMPORTANTES
    val time: String? = null,
    val location: String? = null,
    val address: String? = null,
    val capacity: Int? = null,
    val price: Double? = null,
    val currency: String? = null,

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
    val free: Boolean? = null,
) {
    val isEvent: Boolean get() = postType == "event"
    val isComplimentary: Boolean get() = isFree || free == true || price == 0.0
}
