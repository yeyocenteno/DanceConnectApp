package com.example.danceconnectapp.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.danceconnectapp.R
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.theme.disciplineAccent
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale

internal fun DanceClass.scheduledDateForDetail(): String? =
    date?.takeIf { it.isNotBlank() && !eventDate.isNullOrBlank() }

internal fun getDaysRemaining(dateString: String?, today: LocalDate = LocalDate.now()): Long? {
    if (dateString == null) return null
    return try {
        val classDate = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE)
        ChronoUnit.DAYS.between(today, classDate).takeIf { it >= 0 }
    } catch (_: DateTimeParseException) {
        null
    }
}

internal fun DanceClass.scheduledCountdownLabel(today: LocalDate = LocalDate.now()): String? =
    when (val daysRemaining = getDaysRemaining(scheduledDateForDetail(), today)) {
        null -> null
        0L -> "¡Es HOY!"
        1L -> "Mañana"
        else -> "Faltan $daysRemaining días"
    }

internal fun formatReadableDate(isoDate: String): String {
    return try {
        val parsed = LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
        val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.forLanguageTag("es-MX"))
        parsed.format(formatter).replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        isoDate
    }
}

@Composable
fun ClassDetailContent(
    classId: String,
    danceClass: DanceClass,
    navController: NavController,
    viewModel: ClassDetailViewModel,
    onClose: () -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    publisherName: String = "User",
    publisherId: String?,
    publisherUsername: String?,
    publisherImageUrl: String?,
    onPublisherClick: (String) -> Unit,
    onDeleteClass: (String) -> Unit
) {
    val context = LocalContext.current
    val currentUserId by viewModel.currentUserId.collectAsState()
    val scheduledDate = danceClass.scheduledDateForDetail()
    val dateText = scheduledDate?.let(::formatReadableDate)
        ?: danceClass.publishDate?.takeIf { it.isNotBlank() }?.let {
            "Publicado el ${formatReadableDate(it)}"
        }
    val isCurrentUserPublisher = currentUserId == danceClass.publisherId

    val showSoonMessage: () -> Unit = {
        Toast.makeText(context, "Función disponible próximamente", Toast.LENGTH_SHORT).show()
    }

    val remoteImage = remember(danceClass.imageUrl) { remotePublicationImageUrl(danceClass.imageUrl) }
    var showFullScreenImage by remember(remoteImage) { mutableStateOf(false) }
    val playlist = danceClass.playlistLink()

    // Resolución de disciplina, subdisciplina y color sutil
    val resolvedDiscipline = danceClass.discipline?.takeIf { it.isNotBlank() }
        ?: danceClass.style?.takeIf { it.isNotBlank() }
        ?: "Disciplina artística"
    val resolvedSubdiscipline = danceClass.subdiscipline?.takeIf { it.isNotBlank() }
    val subtleDisciplineColor = disciplineAccent(danceClass.discipline)

    val scheduleText = danceClass.scheduleLabel()
    val daysBadgeText = danceClass.scheduledCountdownLabel()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        // --- 1. IMAGEN PRINCIPAL + TÍTULO + BADGE SUTIL DE DISCIPLINA ---
        Box(
            modifier = Modifier
                .height(260.dp)
                .fillMaxWidth()
                .clickable(enabled = remoteImage != null) { showFullScreenImage = true }
        ) {
            PublicationImage(
                imageUrl = remoteImage,
                contentDescription = danceClass.title,
                modifier = Modifier.fillMaxSize(),
                accent = subtleDisciplineColor,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.50f to MaterialTheme.colorScheme.scrim.copy(alpha = 0.18f),
                            0.72f to MaterialTheme.colorScheme.scrim.copy(alpha = 0.66f),
                            1f to MaterialTheme.colorScheme.scrim.copy(alpha = 0.88f),
                        )
                    )
            )

            DetailHeaderAction(
                icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = "Favorito",
                onClick = onToggleFavorite,
                tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
            )

            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isCurrentUserPublisher && !danceClass.id.isNullOrEmpty()) {
                    DetailHeaderAction(
                        icon = Icons.Filled.Delete,
                        contentDescription = "Borrar publicación",
                        onClick = { onDeleteClass(danceClass.id) },
                        background = MaterialTheme.colorScheme.errorContainer,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
                DetailHeaderAction(Icons.Filled.Close, "Cerrar", onClick = onClose)
            }

            // Título + Disciplina/Subdisciplina en la parte inferior de la foto
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(subtleDisciplineColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = resolvedDiscipline,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    if (resolvedSubdiscipline != null) {
                        Text(
                            text = " · $resolvedSubdiscipline",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = danceClass.title ?: "Sin título",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    lineHeight = 30.sp
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {

            // --- 2. PUBLICADOR ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !danceClass.publisherId.isNullOrEmpty()) {
                        val id = danceClass.publisherId
                        if (id != null) {
                            if (id == currentUserId) {
                                navController.navigate("profile")
                            } else {
                                onPublisherClick(id)
                            }
                        }
                    }
                    .padding(vertical = 4.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(publisherImageUrl),
                    contentDescription = "Perfil de $publisherUsername",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Publicado por",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        text = publisherUsername ?: "Usuario",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp
                    )
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = "Ir al perfil", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- 3. TARJETA DESTACADA: CUÁNDO ES, HORA Y DÍAS RESTANTES ---
            if (dateText != null || scheduleText != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (dateText != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Filled.CalendarToday,
                                        contentDescription = "Fecha",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        if (scheduledDate != null) {
                                            Text(
                                                text = if (danceClass.postType == "event") "Fecha del evento" else "Fecha de la clase",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = dateText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                if (daysBadgeText != null) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text(
                                            text = daysBadgeText,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Fila de horario (solo si el usuario puso hora de inicio / fin)
                        if (scheduleText != null) {
                            if (dateText != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Schedule,
                                    contentDescription = "Horario",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Horario",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = scheduleText,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- 4. FICHA DE DETALLES CLAVE (DISCIPLINA, NIVEL, INSTRUCTOR, UBICACIÓN) ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Disciplina + Subdisciplina en texto más pequeño
                    DetailInfoRow(
                        icon = Icons.Filled.Category,
                        label = "Disciplina",
                        value = resolvedDiscipline,
                        subValue = resolvedSubdiscipline,
                        accentColor = subtleDisciplineColor
                    )

                    if (!danceClass.difficulty.isNullOrBlank() &&
                        !(danceClass.isEvent && danceClass.difficulty == EVENT_DIFFICULTY)
                    ) {
                        DetailInfoRow(
                            icon = Icons.Filled.SignalCellularAlt,
                            label = "Nivel",
                            value = danceClass.difficulty
                        )
                    }

                    if (!danceClass.instructorName.isNullOrBlank()) {
                        DetailInfoRow(
                            icon = Icons.Filled.School,
                            label = "Instructor",
                            value = danceClass.instructorName
                        )
                    }

                    danceClass.priceLabel()?.let { price ->
                        DetailInfoRow(icon = Icons.Filled.Payments, label = "Precio", value = price)
                    }
                    danceClass.locationLabel()?.let { location ->
                        DetailInfoRow(icon = Icons.Filled.Place, label = "Ubicación", value = location)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // --- 5. DESCRIPCIÓN ---
            Text(
                text = if (danceClass.isEvent) "Sobre el evento" else "Sobre la clase",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = danceClass.description?.takeIf { it.isNotBlank() }
                    ?: "No hay descripción disponible.",
                lineHeight = 22.sp,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(22.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(18.dp))

            // --- 6. BOTONES DE ACCIÓN ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ActionButton(icon = Icons.Filled.EventAvailable, text = "Reservar", onClick = showSoonMessage)
                ActionButton(icon = Icons.Filled.Email, text = "Contactar", onClick = showSoonMessage)
                ActionButton(icon = Icons.Filled.Chat, text = "Mensaje", onClick = showSoonMessage)
            }

            // --- 7. SPOTIFY ---
            if (playlist != null) {
                Spacer(modifier = Modifier.height(22.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "Playlist de Spotify", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { context.openSpotifyLink(playlist) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.spotify_logo_placeholder),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir en Spotify", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showFullScreenImage && remoteImage != null) {
        FullScreenImageDialog(
            imageUrl = remoteImage,
            onDismiss = { showFullScreenImage = false }
        )
    }
}

@Composable
private fun DetailHeaderAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    background: Color = MaterialTheme.colorScheme.surface,
) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Box(
            modifier = Modifier.size(36.dp).background(background, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun FullScreenImageDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            PublicationImage(
                imageUrl = imageUrl,
                contentDescription = "Imagen de la publicación a pantalla completa",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    subValue: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accentColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subValue.isNullOrBlank()) {
                Text(
                    text = subValue,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ActionButton(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = text, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
    }
}
