package com.example.danceconnectapp.data

import androidx.compose.ui.graphics.Color

data class ArtDiscipline(
    val id: String,
    val name: String,
    val color: Color,
    val subdisciplines: List<String>
)

object ArtDisciplines {

    val all: List<ArtDiscipline> = listOf(
        ArtDiscipline(
            id = "dance",
            name = "Danza",
            color = Color(0xFF7B61FF), // Morado vibrante
            subdisciplines = DanceStyles.all
        ),
        ArtDiscipline(
            id = "music",
            name = "Música",
            color = Color(0xFF00A896), // Verde esmeralda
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
            color = Color(0xFFE05A47), // Coral / Terracota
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
            color = Color(0xFFD9822B), // Ámbar cálido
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
            color = Color(0xFF2B7A78), // Azul petróleo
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
            color = Color(0xFF3A6EA5), // Azul acero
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
            color = Color(0xFFC04ABC), // Magenta artístico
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