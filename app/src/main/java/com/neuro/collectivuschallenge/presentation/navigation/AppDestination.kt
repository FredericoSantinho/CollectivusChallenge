package com.neuro.collectivuschallenge.presentation.navigation

sealed class AppDestination(
    val route: String,
) {
    object CardList : AppDestination("card_list")

    object CardDetail : AppDestination("card_detail/{cardId}") {
        fun createRoute(cardId: String) = "card_detail/$cardId"
    }
}
