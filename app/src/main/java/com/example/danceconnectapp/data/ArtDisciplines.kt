package com.example.danceconnectapp.data

import androidx.compose.ui.graphics.Color

data class ArtDiscipline(
    val id: String,
    val name: String,
    val lightAccent: Color,
    val darkAccent: Color,
    val subdisciplines: List<String>
)

object ArtDisciplines {

    val all: List<ArtDiscipline> = listOf(
        ArtDiscipline(
            id = "dance",
            name = "Danza",
            lightAccent = Color(0xFF5144B2),
            darkAccent = Color(0xFFBEC2FF),
            subdisciplines = DanceStyles.all
        ),
        ArtDiscipline(
            id = "music",
            name = "Música",
            lightAccent = Color(0xFF08685F),
            darkAccent = Color(0xFF83D8C6),
            subdisciplines = listOf(
                "Producción Musical",
                "Piano / Teclado",
                "Guitarra",
                "Bajo",
                "Batería / Percusión",
                "Violín / Cuerdas",
                "Vientos / Metales",
                "Teoría Musical y Composición",
                "DJ / Mezcla"
            )
        ),
        ArtDiscipline(
            id = "singing",
            name = "Canto y Voz",
            lightAccent = Color(0xFF96345D),
            darkAccent = Color(0xFFF4AACB),
            subdisciplines = listOf(
                "Técnica Vocal",
                "Canto Pop / R&B",
                "Canto Urbano",
                "Canto Lírico",
                "Coro y Armonía",
                "Doblaje y Locución"
            )
        ),
        ArtDiscipline(
            id = "theater",
            name = "Teatro y Actuación",
            lightAccent = Color(0xFF78449C),
            darkAccent = Color(0xFFDEB3F4),
            subdisciplines = listOf(
                "Actuación Teatral",
                "Actuación frente a Cámara",
                "Improvisación",
                "Teatro Musical",
                "Expresión Corporal",
                "Dramaturgia y Guion",
                "Dirección Escénica"
            )
        ),
        ArtDiscipline(
            id = "plastic_arts",
            name = "Artes Plásticas",
            lightAccent = Color(0xFF176287),
            darkAccent = Color(0xFF9BD5F4),
            subdisciplines = listOf(
                "Pintura (Óleo / Acrílico / Acuarela)",
                "Dibujo e Ilustración",
                "Escultura",
                "Cerámica y Modelado",
                "Grabado",
                "Muralismo y Arte Urbano",
                "Arte Digital"
            )
        ),
        ArtDiscipline(
            id = "audiovisual",
            name = "Fotografía y Audiovisual",
            lightAccent = Color(0xFF335B85),
            darkAccent = Color(0xFFA9CFFF),
            subdisciplines = listOf(
                "Fotografía de Retrato",
                "Fotografía Escénica / Eventos",
                "Dirección de Video",
                "Edición y Montaje",
                "Cine y Cortometraje",
                "Iluminación"
            )
        ),
        ArtDiscipline(
            id = "circus_movement",
            name = "Artes Circenses",
            lightAccent = Color(0xFF713884),
            darkAccent = Color(0xFFE3ACF5),
            subdisciplines = listOf(
                "Acrobacia de Piso",
                "Danza Aérea / Telas",
                "Aro Aéreo",
                "Malabares",
                "Contorsión y Flexibilidad",
                "Clown"
            )
        )
    )

    fun findByName(name: String?): ArtDiscipline? =
        all.find { it.name.equals(name, ignoreCase = true) }

    fun findById(id: String?): ArtDiscipline? =
        all.find { it.id.equals(id, ignoreCase = true) }
}