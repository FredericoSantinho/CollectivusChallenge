package com.neuro.collectivuschallenge.presentation.screens.card.detail.uistate

import com.neuro.collectivuschallenge.presentation.model.CardDetailUiModel

data class CardDetailUiState(
    val isLoading: Boolean = false,
    val card: CardDetailUiModel? = null,
    val errorMessage: String? = null,
)
