package com.example.danceconnectapp.data.model


data class DanceClass(
    val id: String?,
    val title: String,
    val style: String,
    val difficulty: String,
    val date: String,
    val imageUrl: String,

    // 🔥 CAMPOS REQUERIDOS DEL PUBLICADOR (Usuario que creó la clase)
    val publisherId: String? = null, // 🔥 CAMBIO: Habilitar anulabilidad (String?)
    val publisherUsername: String? = null, // 🔥 CAMBIO: Habilitar anulabilidad (String?)
    val publisherImageUrl: String? = null,    // URL de la imagen de perfil del publicador

    // --- CAMPOS DE DETALLE EXISTENTES ---
    val instructorName: String = "Instructor Desconocido", //Opcional
    val description: String = "Aprende los mejores pasos en esta clase intensiva diseñada para mejorar tu técnica y ritmo.",
    val spotifyPlaylistUrl: String? = null, //Opcional
    val publishDate: String,

    // 💡 CAMPOS ADICIONALES IMPORTANTES
    val time: String,  //Opcional               // Hora de inicio de la clase (ej: "19:30")
    val location: String, //Opcional
    val address: String, //Opcional  // Nombre del estudio o ubicación (ej: "Estudio Central")
    val capacity: Int, //Opcional
    val price: Double = 0.0, //Opcional
    val currency: String, //Opcional

    val currentAttendees: Int = 0,    // Cantidad actual de asistentes registrados.
    val isAvailable: Boolean = true,
    val totalFavorites: Int = 0
)