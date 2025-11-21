package com.example.danceconnectapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.danceconnectapp.ui.theme.AppBackground // Importa tus colores
import com.example.danceconnectapp.ui.theme.ElegantBrown
import com.example.danceconnectapp.ui.theme.PrimaryIconColor
import com.example.danceconnectapp.ui.theme.SecondaryTextColor
import com.example.danceconnectapp.ui.theme.UnreadNotificationBackground
import com.example.danceconnectapp.ui.theme.DividerColor
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NotificationPanel(
    isVisible: Boolean,
    onClose: () -> Unit,
    notifications: List<AppNotification>
) {
    BackHandler(enabled = isVisible) {
        onClose()
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }) + fadeOut(),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable { onClose() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.80f) // Un poco más ancho para más espacio
                    .align(Alignment.CenterEnd)
                    .background(AppBackground) // Usa tu color de fondo principal
                    .clickable(enabled = false) {}
                    .imePadding() // Maneja el teclado si hay TextField
            ) {
                // CABECERA MODERNA CON MARGEN SUPERIOR
                TopAppBar(
                    title = {
                        Text(
                            "Notificaciones",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black // Color de tu app
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack, // Icono de flecha más común para "volver"
                                contentDescription = "Cerrar Notificaciones",
                                tint = PrimaryIconColor // Un color más neutro para el icono
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White, // Fondo blanco para la barra superior
                        titleContentColor = Color.Black // Color del título
                    ),
                    modifier = Modifier.padding(top = 16.dp) // ⭐️ MARGEN SUPERIOR ⭐️
                )

                // Un separador sutil
                Divider(color = DividerColor, thickness = 1.dp)

                val now = LocalDateTime.now()
                val (newNotifications, oldNotifications) = notifications.partition {
                    ChronoUnit.DAYS.between(it.date, now) <= 7
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (newNotifications.isNotEmpty()) {
                        stickyHeader {
                            SectionHeader("Nuevas")
                        }
                        items(newNotifications) { notification ->
                            NotificationItemView(notification)
                            Divider(color = DividerColor, thickness = 0.5.dp) // Divisor entre items
                        }
                    }

                    if (oldNotifications.isNotEmpty()) {
                        stickyHeader {
                            SectionHeader("Anteriores")
                        }
                        items(oldNotifications) { notification ->
                            NotificationItemView(notification)
                            Divider(color = DividerColor, thickness = 0.5.dp) // Divisor entre items
                        }
                    }

                    if (newNotifications.isEmpty() && oldNotifications.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    "No tienes notificaciones",
                                    color = SecondaryTextColor, // Color minimalista
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Surface(
        color = AppBackground, // Usa el color de fondo de la app
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text.uppercase(), // En mayúsculas para más énfasis
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, // Un poco menos negrita
            color = PrimaryIconColor, // Un gris más oscuro
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun NotificationItemView(notification: AppNotification) {
    // Icono general para todas las notificaciones (opcional, podrías mantener la diferenciación por tipo)
    val icon = Icons.Default.Notifications // Un icono de notificación general

    // Color del icono: más minimalista, usa un gris oscuro general
    val iconTint = PrimaryIconColor

    val formatter = DateTimeFormatter.ofPattern("dd MMM, HH:mm")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (!notification.isRead) UnreadNotificationBackground else Color.White) // Fondo crema para no leídas
            .clickable { /* Lógica para marcar como leída o abrir detalle */ }
            .padding(vertical = 12.dp, horizontal = 16.dp), // Padding ajustado
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.
            size(20.dp) // Icono un poco más pequeño
                .padding(end = 4.dp) // Espacio a la derecha del icono
        )
        Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido

        Column {
            Text(
                text = notification.title,
                fontWeight = if (!notification.isRead) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = 15.sp,
                color = if (!notification.isRead) ElegantBrown else Color.Black // El título no leído usa ElegantBrown
            )
            Spacer(modifier = Modifier.height(2.dp)) // Espacio mínimo
            Text(
                text = notification.message,
                fontSize = 13.sp,
                color = SecondaryTextColor, // Gris más suave
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notification.date.format(formatter),
                fontSize = 11.sp,
                color = SecondaryTextColor // Gris más suave para la fecha
            )
        }
    }
    // El Divider se añade en LazyColumn para controlarlo mejor entre los items.
}