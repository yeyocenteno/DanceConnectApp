package com.example.danceconnectapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape // Importación necesaria
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Importa tus colores personalizados
import com.example.danceconnectapp.ui.theme.PrimaryIconColor
import com.example.danceconnectapp.ui.theme.SecondaryTextColor
import com.example.danceconnectapp.ui.theme.UnreadNotificationBackground
import com.example.danceconnectapp.ui.theme.DividerColor
import com.example.danceconnectapp.ui.theme.ElegantBrown
import com.example.danceconnectapp.ui.theme.WhiteCard
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotificationPanel(
    isVisible: Boolean,
    onClose: () -> Unit,
    notifications: List<AppNotification>
) {
    BackHandler(enabled = isVisible) {
        onClose()
    }

    // ⭐ 4. CONTROL DEL OVERLAY: Usamos un Box principal para el overlay
    Box(modifier = Modifier.fillMaxSize()) {
        // ⭐ El Overlay aparece instantáneamente con FadeIn para evitar el deslizamiento
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(initialAlpha = 0.0f),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable { onClose() } // Cierra al tocar fuera
            )
        }

        // ⭐ El Panel Deslizante (la ModalDrawerSheet simulada)
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }),
            exit = slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }),
            modifier = Modifier.fillMaxSize()
        ) {
            // Contenedor del Panel
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.80f)
                    .align(Alignment.CenterEnd)
                    .clickable(enabled = false) {},
                drawerContainerColor = WhiteCard,
                // ⭐ 2. BORDES REDONDEADOS: Aplicamos un shape con bordes redondeados solo a la izquierda
                drawerShape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
            ) {
                // ⭐ 3. ESPACIADO/MARGEN AL MARCO DEL MODAL: Se agrega padding horizontal y superior aquí
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)) {

                    // --- 1. ENCABEZADO Y TÍTULO ---
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        // ⭐ Margen superior bajado más (ya está incluido en el vertical = 24.dp del Column padre)

                        // Imitamos el estilo del encabezado (Ej: "FILTRAR CLASES")

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Icono para cerrar
                            IconButton(onClick = onClose) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Cerrar Notificaciones",
                                    tint = ElegantBrown
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            // ⭐ Ajuste del texto: Negro y un poco más chica la letra (usamos titleMedium)
                            Text(
                                "Panel de Notificaciones",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp, // Texto más pequeño que titleLarge (22.sp)
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = Color.Black
                            )
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp)) // Ya tiene padding horizontal del padre

                    // --- 2. CONTENIDO PRINCIPAL (Lista de Notificaciones) ---
                    val now = LocalDateTime.now()
                    val (newNotifications, oldNotifications) = notifications.partition {
                        ChronoUnit.DAYS.between(it.date, now) <= 7
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        // Retiramos el padding de aquí, ya lo maneja el padre.
                    ) {
                        if (newNotifications.isNotEmpty()) {
                            stickyHeader {
                                // SectionHeader mantiene su padding horizontal interno
                                SectionHeader("Nuevas")
                            }
                            items(newNotifications) { notification ->
                                NotificationItemView(notification, isInsideModal = true)
                                Divider(color = DividerColor, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 0.dp))
                            }
                        }

                        if (oldNotifications.isNotEmpty()) {
                            stickyHeader {
                                SectionHeader("Anteriores")
                            }
                            items(oldNotifications) { notification ->
                                NotificationItemView(notification, isInsideModal = true)
                                Divider(color = DividerColor, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 0.dp))
                            }
                        }

                        if (newNotifications.isEmpty() && oldNotifications.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        "No tienes notificaciones",
                                        color = SecondaryTextColor,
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
}

// Composables auxiliares
@Composable
fun SectionHeader(text: String) {
    Surface(
        color = WhiteCard, // Fondo gris claro, como el área de chips de filtro
        modifier = Modifier
            .fillMaxWidth()
            // Se usa el clip para asegurar que el sticky header no rompa los bordes redondeados
            .clip(MaterialTheme.shapes.small)
    ) {
        // El padding horizontal se reduce aquí para compensar el padding del Column padre
        Text(
            text = text.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = ElegantBrown,
            modifier = Modifier.padding(horizontal = 0.dp, vertical = 8.dp)
        )
    }
}

// Modificamos NotificationItemView para manejar mejor el padding dentro del modal
@Composable
fun NotificationItemView(notification: AppNotification, isInsideModal: Boolean) {
    // ... (Mismo código interior)

    val icon = Icons.Default.Notifications
    val iconTint = PrimaryIconColor

    val formatter = DateTimeFormatter.ofPattern("dd MMM, HH:mm")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (!notification.isRead) UnreadNotificationBackground else Color.White)
            .clickable { /* Lógica para marcar como leída o abrir detalle */ }
            // ⭐ Eliminamos el padding horizontal de 16.dp aquí ya que el Column padre ya lo tiene
            .padding(vertical = 12.dp, horizontal = 0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ... (Contenido de Icono y Column de texto)
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
                .padding(end = 4.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = notification.title,
                fontWeight = if (!notification.isRead) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = 15.sp,
                color = if (!notification.isRead) ElegantBrown else Color.Black
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = notification.message,
                fontSize = 13.sp,
                color = SecondaryTextColor,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notification.date.format(formatter),
                fontSize = 11.sp,
                color = SecondaryTextColor
            )
        }
    }
}