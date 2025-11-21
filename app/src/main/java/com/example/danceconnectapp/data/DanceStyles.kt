package com.example.danceconnectapp.data

object DanceStyles {

    val urban = listOf(
        "Hip-Hop",
        "Dancehall",
        "Afrobeat",
        "Reggaetón",
        "Heels",
        "Commercial Dance",
        "Breakdance",
        "Popping & Locking"
    )

    val contemporary = listOf(
        "Contemporáneo",
        "Jazz",
        "Modern Jazz",
        "Lyrical Jazz",
        "Experimental"
    )

    val ballet = listOf(
        "Ballet Clásico",
        "Ballet Neoclásico",
        "Puntas"
    )

    val folklore = listOf(
        "Folklore Mexicano",
        "Salsa",
        "Bachata",
        "Merengue",
        "Flamenco",
        "Tango",
        "Danza Árabe"
    )

    val all: List<String> =
        urban + contemporary + ballet + folklore
}
