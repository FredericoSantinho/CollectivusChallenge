package com.neuro.collectivuschallenge.presentation.screens.card.list

sealed interface CardListUiEvent {
    data object NavigateBack : CardListUiEvent

    data class ShowSnackbar(
        val message: String,
    ) : CardListUiEvent

    data class NavigateToCardDetails(
        val cardId: String,
    ) : CardListUiEvent
}
