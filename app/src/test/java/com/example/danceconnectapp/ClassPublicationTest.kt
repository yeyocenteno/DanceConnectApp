package com.example.danceconnectapp

import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.remote.toClassPostBody
import com.example.danceconnectapp.data.remote.toPublicationResult
import com.example.danceconnectapp.ui.screens.ClassPublicationForm
import com.example.danceconnectapp.ui.screens.PublicationType
import com.example.danceconnectapp.ui.screens.getDaysRemaining
import com.example.danceconnectapp.ui.screens.scheduledCountdownLabel
import com.example.danceconnectapp.ui.screens.scheduledDateForDetail
import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.time.LocalDate

class ClassPublicationTest {
    private val gson = Gson()
    private val selectedDate = LocalDate.of(2030, 7, 15)
    private val form = ClassPublicationForm(
        title = "Bachata inicial",
        discipline = "Danza",
        difficulty = "Principiante",
        date = selectedDate,
        imageUrl = "https://images.example.invalid/bachata.png",
    )

    @Test
    fun formUsesInstructorForClassesAndEncargadoForEvents() {
        assertEquals("Instructor", PublicationType.CLASS.instructorLabel)
        assertEquals("Encargado", PublicationType.EVENT.instructorLabel)
    }

    @Test
    fun blankPriceIsAnExplicitJsonNull() {
        val publication = requireNotNull(form.toDanceClass())

        assertNull(publication.price)
        assertTrue(publication.asJson().get("price").isJsonNull)
    }

    @Test
    fun instructorIsNullWhenBlankAndTrimmedWhenProvided() {
        for (text in listOf("", "  \t  ")) {
            val publication = requireNotNull(form.copy(instructor = text).toDanceClass())
            assertNull(publication.instructorName)
            assertTrue(publication.asJson().get("instructorName").isJsonNull)
        }

        val publication = requireNotNull(form.copy(instructor = "  Ana Pérez  ").toDanceClass())
        assertEquals("Ana Pérez", publication.asJson().get("instructorName").asString)
    }

    @Test
    fun freeEventClearsPriceEvenIfTheFormStillContainsAnAmount() {
        val publication = requireNotNull(
            form.copy(type = PublicationType.EVENT, isFree = true, price = "150.50").toDanceClass()
        )

        assertTrue(publication.isFree)
        assertNull(publication.price)
        val body = publication.asJson()
        assertTrue(body.get("isFree").asBoolean)
        assertTrue(body.get("price").isJsonNull)
        assertFalse(body.has("free"))
    }

    @Test
    fun eventWithoutDateIsBlocked() {
        assertNull(form.copy(type = PublicationType.EVENT, date = null).toDanceClass())
    }

    @Test
    fun eventUsesTheBackendDifficultyWithoutASelection() {
        for (previousSelection in listOf("", "Avanzado")) {
            val event = requireNotNull(
                form.copy(type = PublicationType.EVENT, difficulty = previousSelection).toDanceClass()
            ).asJson()
            assertEquals("event", event.get("postType").asString)
            assertEquals("No aplica", event.get("difficulty").asString)
        }
    }

    @Test
    fun classKeepsTheDifficultySelectedInAdvancedOptions() {
        val publication = requireNotNull(form.copy(difficulty = "Avanzado").toDanceClass())
        assertEquals("Avanzado", publication.asJson().get("difficulty").asString)
        assertNull(form.copy(difficulty = "").toDanceClass())
    }

    @Test
    fun eventDateIncludesStartTimeWithoutZoneOrSeconds() {
        val publication = requireNotNull(
            form.copy(type = PublicationType.EVENT, startTime = "23:30", price = "125,50").toDanceClass()
        )

        assertEquals("2030-07-15T23:30", publication.asJson().get("eventDate").asString)
        assertEquals(125.5, publication.asJson().get("price").asDouble, 0.0)
    }

    @Test
    fun eventDateDefaultsToLocalMidnightWhenStartTimeIsAbsent() {
        val publication = requireNotNull(form.copy(type = PublicationType.EVENT).toDanceClass())

        assertEquals("2030-07-15T00:00", publication.asJson().get("eventDate").asString)
    }

    @Test
    fun classSendsTheSelectedDateWithTheStartTimeOrMidnight() {
        val classForm = form.copy(date = LocalDate.of(2026, 12, 16))
        val withTime = requireNotNull(classForm.copy(startTime = "18:00").toDanceClass()).asJson()
        val withoutTime = requireNotNull(classForm.toDanceClass()).asJson()

        assertEquals("class", withTime.get("postType").asString)
        assertEquals("2026-12-16", withTime.get("date").asString)
        assertEquals("2026-12-16T18:00", withTime.get("eventDate").asString)
        assertEquals("2026-12-16T00:00", withoutTime.get("eventDate").asString)
    }

    @Test
    fun detailUsesAScheduledDayOnlyWhenEventDateExists() {
        val legacy = DanceClass(date = "2026-12-08", publishDate = "2026-12-08")

        assertNull(legacy.scheduledDateForDetail())
        assertNull(legacy.copy(eventDate = "").scheduledDateForDetail())
        assertEquals(
            "2026-12-16",
            legacy.copy(date = "2026-12-16", eventDate = "2026-12-17T05:30:00+00:00")
                .scheduledDateForDetail(),
        )
    }

    @Test
    fun detailCountdownOnlyUsesAValidScheduledDate() {
        val today = LocalDate.of(2026, 12, 16)
        val legacy = DanceClass(date = "2026-12-16", publishDate = "2026-12-16")
        val scheduled = legacy.copy(eventDate = "2026-12-16T18:00:00+00:00")

        assertNull(getDaysRemaining(legacy.scheduledDateForDetail(), today))
        assertNull(legacy.scheduledCountdownLabel(today))
        assertEquals("¡Es HOY!", scheduled.scheduledCountdownLabel(today))
        assertEquals(0L, getDaysRemaining(scheduled.scheduledDateForDetail(), today))
        assertEquals(1L, getDaysRemaining(scheduled.scheduledDateForDetail(), today.minusDays(1)))
        assertNull(getDaysRemaining(scheduled.scheduledDateForDetail(), today.plusDays(1)))
        assertNull(getDaysRemaining("fecha inválida", today))
    }

    @Test
    fun clientRejectsAnInvertedScheduleAndAcceptsEqualTimes() {
        assertNull(form.copy(startTime = "18:00", endTime = "17:59").toDanceClass())
        val equalTimes = requireNotNull(form.copy(startTime = "18:00", endTime = "18:00").toDanceClass())
        assertEquals(equalTimes.startTime, equalTimes.endTime)
    }

    @Test
    fun clientRejectsInvalidPricesAndPreservesExplicitZero() {
        for (price in listOf("-0.01", "NaN", "1.001", "100000000", "texto")) {
            assertNull(price, form.copy(price = price).toDanceClass())
        }
        val publication = requireNotNull(form.copy(price = "0").toDanceClass())
        assertEquals(0.0, publication.asJson().get("price").asDouble, 0.0)
    }

    @Test
    fun simpleClassRetainsTheExistingRequestFields() {
        val publication = requireNotNull(
            form.copy(subdiscipline = "Bachata", startTime = "18:00", endTime = "19:00")
                .toDanceClass(publishDate = LocalDate.of(2030, 7, 10))
        ).copy(publisherId = "test-id", publisherUsername = "test_user", publisherImageUrl = "")

        val expected = gson.fromJson(
            """{
                "id":"", "title":"Bachata inicial", "style":"Bachata", "difficulty":"Principiante",
                "date":"2030-07-15", "imageUrl":"https://images.example.invalid/bachata.png",
                "publisherId":"test-id", "publisherUsername":"test_user", "publisherImageUrl":"",
                "instructorName":null, "description":"Descripción pendiente.",
                "publishDate":"2030-07-10", "time":"18:00", "location":"", "address":"",
                "capacity":30, "price":null, "currency":"MXN", "discipline":"Danza",
                "subdiscipline":"Bachata", "startTime":"18:00", "endTime":"19:00",
                "currentAttendees":0, "isAvailable":true, "totalFavorites":0,
                "postType":"class", "isFree":false, "eventDate":"2030-07-15T18:00"
            }""", JsonObject::class.java
        )
        assertEquals(expected, publication.asJson())
    }

    @Test
    fun anOlderResponseWithUnknownFieldsKeepsTheModelDefaults() {
        val publication = gson.fromJson("""{"id":"legacy","extra":42}""", DanceClass::class.java)

        assertEquals("legacy", publication.id)
        assertEquals("class", publication.postType)
        assertFalse(publication.isFree)
        assertNull(publication.eventDate)
        assertNull(publication.price)
        assertNull(publication.free)
    }

    @Test
    fun successfulPostReturnsTheServerObjectIncludingCalculatedFreeFlag() {
        val published = gson.fromJson(
            """{"id":"server-id","postType":"event","isFree":false,"price":0,"free":true}""",
            DanceClass::class.java
        )

        val result = Response.success(201, published).toPublicationResult().getOrThrow()

        assertSame(published, result)
        assertEquals(true, result.free)
    }

    @Test
    fun clientErrorsSurfaceTheBackendMessage() {
        val json = "application/json".toMediaType()
        val validation = Response.error<DanceClass>(
            400, """{"error":"eventDate es obligatoria para eventos"}""".toResponseBody(json)
        )
        val unauthorized = Response.error<DanceClass>(
            401, """{"msg":"Missing Authorization Header"}""".toResponseBody(json)
        )
        val invalidBody = Response.error<DanceClass>(422, "".toResponseBody(json))

        assertEquals("eventDate es obligatoria para eventos", validation.toPublicationResult().exceptionOrNull()?.message)
        assertEquals("Missing Authorization Header", unauthorized.toPublicationResult().exceptionOrNull()?.message)
        assertEquals("No se pudo publicar (HTTP 422).", invalidBody.toPublicationResult().exceptionOrNull()?.message)
    }

    private fun DanceClass.asJson(): JsonObject {
        val buffer = Buffer()
        toClassPostBody().writeTo(buffer)
        return gson.fromJson(buffer.readUtf8(), JsonObject::class.java)
    }
}
