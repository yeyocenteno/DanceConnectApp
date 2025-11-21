package com.example.danceconnectapp.ui.screens

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Modelo de datos
data class AppNotification(
    val id: Int,
    val title: String,
    val message: String,
    val date: LocalDateTime,
    val isRead: Boolean = false,
    val type: NotificationType = NotificationType.INFO
)

enum class NotificationType {
    INFO, ALERT, SUCCESS
}

// Generador de datos falsos (Mock)
fun getMockNotifications(): List<AppNotification> {
    val now = LocalDateTime.now()
    return listOf(
        AppNotification(1, "Clase Confirmada", "Tu reserva para Salsa ha sido confirmada.", now.minusHours(2), false, NotificationType.SUCCESS),
        AppNotification(2, "Nuevo Mensaje", "El instructor Juan respondió tu pregunta.", now.minusDays(1), false, NotificationType.INFO),
        AppNotification(3, "Recordatorio", "Mañana tienes clase de Jazz a las 18:00.", now.minusDays(3), true, NotificationType.ALERT),
        AppNotification(4, "Pago Recibido", "Hemos procesado tu pago mensual.", now.minusDays(5), true, NotificationType.SUCCESS),
        // Notificaciones antiguas (Más de 7 días)
        AppNotification(5, "Bienvenido", "Gracias por unirte a DanceConnect.", now.minusDays(10), true, NotificationType.INFO),
        AppNotification(6, "Actualización", "Hemos actualizado nuestras políticas de privacidad.", now.minusDays(15), true, NotificationType.INFO),
        AppNotification(7, "Oferta Especial", "50% de descuento en tu primera Masterclass.", now.minusDays(20), true, NotificationType.ALERT)
    )
}