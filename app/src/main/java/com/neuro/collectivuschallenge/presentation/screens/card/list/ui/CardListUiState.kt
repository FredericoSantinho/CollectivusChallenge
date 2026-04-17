package com.neuro.collectivuschallenge.presentation.screens.card.list.ui

import com.neuro.collectivuschallenge.presentation.model.CardBriefListItemUiModel

data class CardListUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val errorMessage: String? = null,
)
