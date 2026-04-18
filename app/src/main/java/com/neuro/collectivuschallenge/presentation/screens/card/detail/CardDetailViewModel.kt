package com.neuro.collectivuschallenge.presentation.screens.card.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuro.collectivuschallenge.domain.usecase.GetCardDetailUseCase
import com.neuro.collectivuschallenge.presentation.mapper.toPresentation
import com.neuro.collectivuschallenge.presentation.screens.card.detail.uievent.CardDetailUiEvent
import com.neuro.collectivuschallenge.presentation.screens.card.detail.uistate.CardDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val getCardDetailUseCase: GetCardDetailUseCase,
    ) : ViewModel() {
        private val cardId: String =
            checkNotNull(savedStateHandle["cardId"]) {
                "cardId is required in SavedStateHandle"
            }

        private val _uiState = MutableStateFlow(CardDetailUiState())
        val uiState = _uiState.asStateFlow()

        private val _uiEvent = MutableSharedFlow<CardDetailUiEvent>()
        val uiEvent = _uiEvent.asSharedFlow()

        init {
            observeCard()
            refresh()
        }

        fun retry() {
            refresh()
        }

        fun onBackClicked() {
            viewModelScope.launch {
                _uiEvent.emit(CardDetailUiEvent.NavigateBack)
            }
        }

        private fun observeCard() {
            viewModelScope.launch {
                getCardDetailUseCase
                    .execute(cardId)
                    .collectLatest { card ->
                        setCard(card?.toPresentation())
                    }
            }
        }

        private fun refresh() {
            viewModelScope.launch {
                showLoading()

                runCatching {
                    getCardDetailUseCase.refresh(cardId)

                    getCardDetailUseCase
                        .execute(cardId)
                        .first()
                        ?.toPresentation()
                }.onSuccess { card ->
                    setCard(card)
                }.onFailure {
                    failedToLoadCard()
                }
            }
        }

        private fun showLoading() {
            _uiState.value =
                _uiState.value.copy(
                    isLoading = true,
                    errorMessage = null,
                )
        }

        private fun setCard(card: com.neuro.collectivuschallenge.presentation.model.CardDetailUiModel?) {
            val currentState = _uiState.value

            val shouldKeepInitialLoader =
                !currentState.hasFinishedInitialLoad &&
                    currentState.isLoading &&
                    card == null

            if (shouldKeepInitialLoader) {
                return
            }

            val shouldIgnoreTransientNullDuringRefresh =
                currentState.hasFinishedInitialLoad &&
                    currentState.isLoading &&
                    currentState.card != null &&
                    card == null

            if (shouldIgnoreTransientNullDuringRefresh) {
                return
            }

            _uiState.value =
                currentState.copy(
                    card = card,
                    isLoading = false,
                    errorMessage = null,
                    hasFinishedInitialLoad = true,
                )
        }

        private suspend fun failedToLoadCard() {
            val hasLocalCard = _uiState.value.card != null

            _uiState.value =
                _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (hasLocalCard) null else "Failed to load card details",
                    hasFinishedInitialLoad = true,
                )

            if (hasLocalCard) {
                showMessage("Showing offline data")
            } else {
                showMessage("Failed to load card details")
            }
        }

        private suspend fun showMessage(message: String) {
            _uiEvent.emit(CardDetailUiEvent.ShowSnackbar(message))
        }
    }
