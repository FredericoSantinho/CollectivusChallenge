package com.neuro.collectivuschallenge.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.neuro.collectivuschallenge.presentation.screens.card.detail.CardDetailScreen
import com.neuro.collectivuschallenge.presentation.screens.card.list.CardListScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val navigator =
        remember(navController) {
            AppNavigator(navController)
        }

    NavHost(
        navController = navController,
        startDestination = AppDestination.CardList.route,
    ) {
        // 📄 LIST
        composable(AppDestination.CardList.route) {
            CardListScreen(
                onCardClick = { cardId ->
                    navigator.navigateToCardDetail(cardId)
                },
            )
        }

        // 📄 DETAIL
        composable(
            route = AppDestination.CardDetail.route,
            arguments =
                listOf(
                    navArgument("cardId") {
                        type = NavType.StringType
                    },
                ),
        ) {
            CardDetailScreen(
                onBackClick = navigator::navigateBack,
            )
        }
    }
}
