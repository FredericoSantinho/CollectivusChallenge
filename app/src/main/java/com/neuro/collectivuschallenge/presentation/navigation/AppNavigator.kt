package com.neuro.collectivuschallenge.presentation.navigation

import androidx.navigation.NavHostController

class AppNavigator(
    private val navController: NavHostController,
) {
    fun navigateToCardDetail(cardId: String) {
        navController.navigate(
            AppDestination.CardDetail.createRoute(cardId),
        )
    }

    fun navigateBack() {
        navController.popBackStack()
    }
}
