package com.neuro.collectivuschallenge.presentation.screens.card.detail.uievent

sealed interface CardDetailUiEvent {
    data object NavigateBack : CardDetailUiEvent

    data class ShowSnackbar(
        val message: String,
    ) : CardDetailUiEvent
}