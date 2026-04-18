package com.neuro.collectivuschallenge.presentation.screens.card.list

import com.neuro.collectivuschallenge.presentation.model.CardBriefUiModel

data class CardListUiState(
    val searchQuery: String = "",
    val cards: List<CardBriefUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val hasFinishedInitialLoad: Boolean = false,
)
