package com.neuro.collectivuschallenge.presentation.screens.card.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import androidx.paging.map
import com.neuro.collectivuschallenge.domain.usecase.GetCardsUseCase
import com.neuro.collectivuschallenge.presentation.mapper.toPresentation
import com.neuro.collectivuschallenge.presentation.screens.card.list.paging.CardsPagingSource
import com.neuro.collectivuschallenge.presentation.screens.card.list.ui.CardListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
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

        private val searchQueryFlow = MutableStateFlow("")

        val uiState =
            searchQueryFlow
                .map { query ->
                    CardListUiState(
                        searchQuery = query,
                    )
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = CardListUiState(),
                )

        @OptIn(ExperimentalCoroutinesApi::class)
        val pagedCards =
            searchQueryFlow
                .debounce(DEBOUNCE_DELAY)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    Pager(
                        config =
                            PagingConfig(
                                pageSize = PAGE_SIZE,
                                initialLoadSize = PAGE_SIZE,
                                enablePlaceholders = false,
                            ),
                        pagingSourceFactory = {
                            CardsPagingSource(
                                getCardsUseCase = getCardsUseCase,
                                query = query,
                                itemsPerPage = PAGE_SIZE,
                            )
                        },
                    ).flow
                }.map { pagingData ->
                    pagingData.map { card ->
                        card.toPresentation()
                    }
                }.cachedIn(viewModelScope)

        fun onCardClicked(cardId: String) {
            viewModelScope.launch {
                _uiEvent.emit(CardListUiEvent.NavigateToCardDetail(cardId))
            }
        }

        fun onSearchQueryChanged(query: String) {
            searchQueryFlow.value = query
        }

        companion object {
            private const val DEBOUNCE_DELAY = 250L
            private const val PAGE_SIZE = 50
        }
    }
