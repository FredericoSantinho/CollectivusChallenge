package com.neuro.collectivuschallenge.presentation.screens.card.detail

sealed interface CardDetailUiEvent {
    data object NavigateBack : CardDetailUiEvent

    data class ShowSnackbar(
        val message: String,
    ) : CardDetailUiEvent
}
