package com.neuro.collectivuschallenge.presentation.screens.card.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuro.collectivuschallenge.domain.usecase.GetCardsUseCase
import com.neuro.collectivuschallenge.presentation.mapper.toPresentation
import com.neuro.collectivuschallenge.presentation.model.CardBriefUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class CardListViewModel
    @Inject
    constructor(
        private val getCardsUseCase: GetCardsUseCase,
    ) : ViewModel() {
        private val _uiEvent = MutableSharedFlow<CardListUiEvent>()
        val uiEvent = _uiEvent.asSharedFlow()

        private val _uiState = MutableStateFlow(CardListUiState())
        val uiState = _uiState.asStateFlow()

        private val searchQueryFlow = MutableStateFlow("")
        private var observeCardsJob: Job? = null

        init {
            observeSearchQuery()
            observeCards(query = "")
            refresh()
        }

        fun onCardClicked(cardId: String) {
            navigateToCardDetails(cardId)
        }

        fun onSearchQueryChanged(query: String) {
            _uiState.value = _uiState.value.copy(searchQuery = query)
            searchQueryFlow.value = query
        }

        fun refresh() {
            viewModelScope.launch {
                showLoading()

                runCatching {
                    getCardsUseCase.refresh()

                    getCardsUseCase
                        .execute(uiState.value.searchQuery)
                        .first()
                        .map { it.toPresentation() }
                }.onSuccess { cards ->
                    setCards(cards)
                }.onFailure {
                    failedToRefreshCards()
                }
            }
        }

        private fun observeSearchQuery() {
            viewModelScope.launch {
                searchQueryFlow
                    .drop(1)
                    .debounce(DEBOUNCE_DELAY)
                    .distinctUntilChanged()
                    .collect { query ->
                        observeCards(query)
                    }
            }
        }

        private fun navigateToCardDetails(cardId: String) {
            viewModelScope.launch {
                _uiEvent.emit(CardListUiEvent.NavigateToCardDetails(cardId))
            }
        }

        private fun observeCards(query: String) {
            observeCardsJob?.cancel()
            observeCardsJob =
                viewModelScope.launch {
                    getCardsUseCase
                        .execute(query)
                        .collect { cards ->
                            setCards(cards.map { it.toPresentation() })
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

        private fun setCards(cards: List<CardBriefUiModel>) {
            val currentState = _uiState.value

            val shouldKeepInitialLoader =
                !currentState.hasFinishedInitialLoad &&
                    currentState.isLoading &&
                    cards.isEmpty()

            if (shouldKeepInitialLoader) {
                return
            }

            val shouldIgnoreTransientEmptyDuringRefresh =
                currentState.hasFinishedInitialLoad &&
                    currentState.isLoading &&
                    currentState.cards.isNotEmpty() &&
                    cards.isEmpty()

            if (shouldIgnoreTransientEmptyDuringRefresh) {
                return
            }

            _uiState.value =
                currentState.copy(
                    cards = cards,
                    isLoading = false,
                    errorMessage = null,
                    hasFinishedInitialLoad = true,
                )
        }

        private suspend fun failedToRefreshCards() {
            val localCards =
                getCardsUseCase
                    .execute(_uiState.value.searchQuery)
                    .first()
                    .map { it.toPresentation() }

            val hasLocalCards = localCards.isNotEmpty()

            _uiState.value =
                _uiState.value.copy(
                    cards = if (hasLocalCards) localCards else emptyList(),
                    isLoading = false,
                    errorMessage = if (hasLocalCards) null else "Failed to load cards",
                    hasFinishedInitialLoad = true,
                )

            if (hasLocalCards) {
                showMessage("Showing offline data")
            } else {
                showMessage("Failed to load cards")
            }
        }

        private suspend fun showMessage(message: String) {
            _uiEvent.emit(CardListUiEvent.ShowSnackbar(message))
        }

        companion object {
            private const val DEBOUNCE_DELAY = 250L
        }
    }
