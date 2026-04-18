package com.neuro.collectivuschallenge.presentation.screens.card.detail.uistate

import com.neuro.collectivuschallenge.presentation.model.CardDetailUiModel

data class CardDetailUiState(
    val isLoading: Boolean = true,
    val card: CardDetailUiModel? = null,
    val errorMessage: String? = null,
    val hasFinishedInitialLoad: Boolean = false,
)
