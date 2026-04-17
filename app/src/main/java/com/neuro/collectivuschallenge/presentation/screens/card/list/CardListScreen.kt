package com.neuro.collectivuschallenge.presentation.screens.card.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.neuro.collectivuschallenge.presentation.model.CardBriefListItemUiModel
import com.neuro.collectivuschallenge.presentation.screens.card.list.components.CardListItem
import com.neuro.collectivuschallenge.presentation.screens.card.list.components.CardListSearchBar
import com.neuro.collectivuschallenge.presentation.screens.card.list.ui.CardListUiState
import com.neuro.collectivuschallenge.presentation.ui.theme.CollectivusChallengeTheme

@Composable
fun CardListScreen(
    onCardClick: (String) -> Unit,
    viewModel: CardListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lazyPagingItems = viewModel.pagedCards.collectAsLazyPagingItems()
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

                is CardListUiEvent.NavigateToCardDetail -> {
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
                lazyPagingItems = lazyPagingItems,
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
    lazyPagingItems: LazyPagingItems<CardBriefListItemUiModel>,
    onCardClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val refreshState = lazyPagingItems.loadState.refresh
    val appendState = lazyPagingItems.loadState.append

    when {
        refreshState is LoadState.Loading && lazyPagingItems.itemCount == 0 -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        refreshState is LoadState.Error && lazyPagingItems.itemCount == 0 -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = refreshState.error.message ?: "Failed to load cards")
            }
        }

        else -> {
            PullToRefreshBox(
                isRefreshing = refreshState is LoadState.Loading,
                onRefresh = { lazyPagingItems.refresh() },
                modifier = modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = CollectivusChallengeTheme.dimens.paddingS),
                ) {
                    if (lazyPagingItems.itemCount == 0) {
                        item {
                            Box(
                                modifier =
                                    Modifier
                                        .fillParentMaxSize()
                                        .padding(top = CollectivusChallengeTheme.dimens.paddingXL),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = "No cards available")
                            }
                        }
                    } else {
                        items(
                            count = lazyPagingItems.itemCount,
                            key = { index -> lazyPagingItems[index]?.id ?: index },
                        ) { index ->
                            val card = lazyPagingItems[index] ?: return@items

                            CardListItem(
                                card = card,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { onCardClick(card.id) },
                            )

                            HorizontalDivider()
                        }

                        if (appendState is LoadState.Loading) {
                            item {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(CollectivusChallengeTheme.dimens.paddingM),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        if (appendState is LoadState.Error) {
                            item {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(CollectivusChallengeTheme.dimens.paddingM),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text =
                                            appendState.error.message
                                                ?: "Failed to load more cards",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
