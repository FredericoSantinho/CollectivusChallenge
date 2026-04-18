package com.neuro.collectivuschallenge.presentation.screens.card.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neuro.collectivuschallenge.R
import com.neuro.collectivuschallenge.presentation.screens.card.list.components.CardListItem
import com.neuro.collectivuschallenge.presentation.screens.card.list.components.CardListSearchBar
import com.neuro.collectivuschallenge.presentation.ui.theme.CollectivusChallengeTheme

@Composable
fun CardListScreen(
    onCardClick: (String) -> Unit,
    viewModel: CardListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CardListUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }

                CardListUiEvent.NavigateBack -> {
                    Unit
                }

                is CardListUiEvent.NavigateToCardDetails -> {
                    onCardClick(event.cardId)
                }
            }
        }
    }

    CollectivusChallengeTheme {
        Scaffold(
            modifier =
                Modifier
                    .statusBarsPadding()
                    .fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CardListSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChanged,
                )
            },
        ) { innerPadding ->
            CardListContent(
                uiState = uiState,
                onRefresh = viewModel::refresh,
                onCardClick = viewModel::onCardClicked,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardListContent(
    uiState: CardListUiState,
    onRefresh: () -> Unit,
    onCardClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading && !uiState.hasFinishedInitialLoad -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.errorMessage != null && uiState.cards.isEmpty() && uiState.hasFinishedInitialLoad -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = uiState.errorMessage)
            }
        }

        else -> {
            PullToRefreshBox(
                isRefreshing = uiState.isLoading && uiState.hasFinishedInitialLoad,
                onRefresh = onRefresh,
                modifier = modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = CollectivusChallengeTheme.dimens.paddingS),
                ) {
                    if (uiState.cards.isEmpty() && !uiState.isLoading && uiState.errorMessage == null && uiState.hasFinishedInitialLoad) {
                        item {
                            Box(
                                modifier =
                                    Modifier
                                        .fillParentMaxSize()
                                        .padding(top = CollectivusChallengeTheme.dimens.paddingXL),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = stringResource(R.string.no_cards_available))
                            }
                        }
                    } else {
                        items(
                            items = uiState.cards,
                            key = { card -> card.id },
                        ) { card ->
                            CardListItem(
                                card = card,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { onCardClick(card.id) },
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
