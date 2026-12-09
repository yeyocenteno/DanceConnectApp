package com.example.danceconnectapp.ui.screens

internal enum class FeedDestination(private val accountAction: String) {
    EVENTS("ver eventos"),
    SEARCH("buscar publicaciones y usuarios"),
    MUSIC("descubrir música"),
    PERSONALIZED("ver tu feed Para ti");

    fun requiredAccountAction(isGuest: Boolean): String? = accountAction.takeIf { isGuest }
}
