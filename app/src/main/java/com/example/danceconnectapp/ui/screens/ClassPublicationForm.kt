package com.example.danceconnectapp.ui.screens

import com.example.danceconnectapp.data.model.DanceClass
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

internal enum class PublicationType(val value: String) {
    CLASS("class"), EVENT("event");

    val instructorLabel: String get() = if (this == EVENT) "Encargado" else "Instructor"
}

internal const val DEFAULT_CLASS_DIFFICULTY = "Nivel Abierto"
internal const val EVENT_DIFFICULTY = "No aplica"

private val eventDateFormat = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm", Locale.ROOT)
private val maxPrice = BigDecimal("99999999.99")

internal data class ClassPublicationForm(
    val title: String,
    val discipline: String,
    val difficulty: String,
    val date: LocalDate?,
    val imageUrl: String,
    val type: PublicationType = PublicationType.CLASS,
    val isFree: Boolean = false,
    val subdiscipline: String? = null,
    val instructor: String = "",
    val description: String = "",
    val spotifyUrl: String = "",
    val startTime: String? = null,
    val endTime: String? = null,
    val location: String = "",
    val address: String = "",
    val capacity: String = "30",
    val price: String = "",
    val currency: String = "MXN",
) {
    private val start = parseTime(startTime)
    private val end = parseTime(endTime)
    private val isFreeEvent = type == PublicationType.EVENT && isFree
    private val amount = price.trim().replace(',', '.').toBigDecimalOrNull()

    val isTimeRangeValid = (startTime == null || start != null) &&
        (endTime == null || end != null) && (start == null || end == null || end >= start)

    val isPriceValid = isFreeEvent || price.isBlank() ||
        (amount != null && amount >= BigDecimal.ZERO && amount <= maxPrice &&
            amount.stripTrailingZeros().scale() <= 2)

    fun toDanceClass(publishDate: LocalDate = LocalDate.now()): DanceClass? {
        val selectedDate = date ?: return null
        val publicationDifficulty = if (type == PublicationType.EVENT) EVENT_DIFFICULTY else difficulty
        if (title.isBlank() || discipline.isBlank() || publicationDifficulty.isBlank() ||
            !isTimeRangeValid || !isPriceValid
        ) return null

        val eventDate = selectedDate.atTime(start ?: LocalTime.MIDNIGHT).format(eventDateFormat)

        return DanceClass(
            id = "",
            title = title,
            style = subdiscipline ?: discipline,
            difficulty = publicationDifficulty,
            date = selectedDate.toString(),
            imageUrl = imageUrl,
            // Cuando el backend soporte menciones, sugerir cuentas al escribir @ y vincular su ID estable.
            // Conservar instructorName como respaldo de texto libre.
            instructorName = instructor.trim().ifEmpty { null },
            description = description.ifBlank { "Descripción pendiente." },
            spotifyPlaylistUrl = spotifyUrl.ifBlank { null },
            publishDate = publishDate.toString(),
            time = startTime.orEmpty(),
            location = location,
            address = address,
            capacity = capacity.toIntOrNull() ?: 30,
            price = if (isFreeEvent) null else amount?.toDouble(),
            currency = currency,
            discipline = discipline,
            subdiscipline = subdiscipline,
            startTime = startTime,
            endTime = endTime,
            postType = type.value,
            isFree = isFreeEvent,
            eventDate = eventDate,
        )
    }
}

private fun parseTime(value: String?): LocalTime? = try {
    value?.let { LocalTime.parse(it) }
} catch (_: DateTimeParseException) {
    null
}
