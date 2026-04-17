package com.neuro.collectivuschallenge.presentation.screens.card.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuro.collectivuschallenge.domain.usecase.GetCardDetailUseCase
import com.neuro.collectivuschallenge.presentation.mapper.toPresentation
import com.neuro.collectivuschallenge.presentation.screens.card.detail.uistate.CardDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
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
            loadCard()
        }

        fun retry() {
            loadCard()
        }

        fun onBackClicked() {
            viewModelScope.launch {
                _uiEvent.emit(CardDetailUiEvent.NavigateBack)
            }
        }

        private fun loadCard() {
            _uiState.value =
                _uiState.value.copy(
                    isLoading = true,
                    errorMessage = null,
                )

            viewModelScope.launch {
                runCatching {
                    getCardDetailUseCase.execute(cardId)
                }.onSuccess { card ->
                    _uiState.value =
                        _uiState.value.copy(
                            isLoading = false,
                            card = card.toPresentation(),
                            errorMessage = null,
                        )
                }.onFailure {
                    _uiState.value =
                        _uiState.value.copy(
                            isLoading = false,
                            card = null,
                            errorMessage = "Failed to load card details",
                        )

                    _uiEvent.emit(CardDetailUiEvent.ShowSnackbar("Failed to load card details"))
                }
            }
        }
    }
