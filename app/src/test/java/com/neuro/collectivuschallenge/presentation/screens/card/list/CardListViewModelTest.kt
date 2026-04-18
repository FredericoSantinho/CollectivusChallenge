package com.neuro.collectivuschallenge.presentation.screens.card.list

import app.cash.turbine.test
import com.neuro.collectivuschallenge.MainDispatcherRule
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.usecase.GetCardsUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `init observes empty local cache and keeps initial loader while first refresh is still running`() =
        runTest {
            val refreshGate = CompletableDeferred<Unit>()
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", emptyList())
                    refreshBlock = { refreshGate.await() }
                }

            val viewModel = CardListViewModel(useCase)

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isLoading)
            assertTrue(state.cards.isEmpty())
            assertNull(state.errorMessage)
            assertFalse(state.hasFinishedInitialLoad)

            refreshGate.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `init with local cached cards shows cached cards while refresh is still running`() =
        runTest {
            val refreshGate = CompletableDeferred<Unit>()
            val cachedCards = listOf(card("1", "Pikachu"))
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", cachedCards)
                    refreshBlock = { refreshGate.await() }
                }

            val viewModel = CardListViewModel(useCase)

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(listOf("1"), state.cards.map { it.id })
            assertNull(state.errorMessage)
            assertTrue(state.hasFinishedInitialLoad)
            assertTrue(state.isLoading)

            refreshGate.complete(Unit)
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `refresh success updates cards from local source`() =
        runTest {
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", emptyList())
                    refreshBlock = {
                        setCards("", listOf(card("1", "Bulbasaur"), card("2", "Charmander")))
                    }
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertNull(state.errorMessage)
            assertTrue(state.hasFinishedInitialLoad)
            assertEquals(listOf("1", "2"), state.cards.map { it.id })
        }

    @Test
    fun `refresh failure with no local cards shows error state and snackbar`() =
        runTest {
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", emptyList())
                    refreshBlock = { }
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = { throw RuntimeException("network error") }

            viewModel.uiEvent.test {
                viewModel.refresh()
                advanceUntilIdle()

                val state = viewModel.uiState.value
                assertFalse(state.isLoading)
                assertTrue(state.cards.isEmpty())
                assertEquals("Failed to load cards", state.errorMessage)
                assertTrue(state.hasFinishedInitialLoad)

                val event = awaitItem()
                assertTrue(event is CardListUiEvent.ShowSnackbar)
                assertEquals(
                    "Failed to load cards",
                    (event as CardListUiEvent.ShowSnackbar).message,
                )

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `refresh failure with local cards shows offline data snackbar and keeps cards`() =
        runTest {
            val cachedCards = listOf(card("1", "Squirtle"))
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", cachedCards)
                    refreshBlock = { }
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = { throw RuntimeException("network error") }

            viewModel.uiEvent.test {
                viewModel.refresh()
                advanceUntilIdle()

                val state = viewModel.uiState.value
                assertFalse(state.isLoading)
                assertEquals(listOf("1"), state.cards.map { it.id })
                assertNull(state.errorMessage)
                assertTrue(state.hasFinishedInitialLoad)

                val event = awaitItem()
                assertTrue(event is CardListUiEvent.ShowSnackbar)
                assertEquals(
                    "Showing offline data",
                    (event as CardListUiEvent.ShowSnackbar).message,
                )

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `refresh ignores transient empty emission while existing cards are visible`() =
        runTest {
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", listOf(card("1", "Old Card")))
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = {
                useCase.setCards("", emptyList())
                useCase.setCards("", listOf(card("2", "New Card")))
            }

            viewModel.refresh()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertEquals(listOf("2"), state.cards.map { it.id })
            assertNull(state.errorMessage)
        }

    @Test
    fun `onCardClicked emits navigate event`() =
        runTest {
            val useCase = FakeGetCardsUseCase().apply { setCards("", emptyList()) }
            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            viewModel.uiEvent.test {
                viewModel.onCardClicked("abc")
                val event = awaitItem()

                assertTrue(event is CardListUiEvent.NavigateToCardDetails)
                assertEquals("abc", (event as CardListUiEvent.NavigateToCardDetails).cardId)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `search query updates ui state immediately`() =
        runTest {
            val useCase = FakeGetCardsUseCase().apply { setCards("", emptyList()) }
            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            viewModel.onSearchQueryChanged("pikachu")

            assertEquals("pikachu", viewModel.uiState.value.searchQuery)
        }

    @Test
    fun `search uses debounce before observing query`() =
        runTest {
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", emptyList())
                    setCards("pikachu", listOf(card("25", "Pikachu")))
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()
            useCase.clearExecuteCalls()

            viewModel.onSearchQueryChanged("pikachu")

            advanceTimeBy(249)
            runCurrent()

            assertTrue(useCase.executeCalls.isEmpty())

            advanceTimeBy(1)
            runCurrent()

            assertTrue(useCase.executeCalls.contains("pikachu"))
            assertEquals(
                listOf("25"),
                viewModel.uiState.value.cards
                    .map { it.id },
            )
        }

    @Test
    fun `search distinctUntilChanged avoids reobserving same query`() =
        runTest {
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", emptyList())
                    setCards("pikachu", listOf(card("25", "Pikachu")))
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            viewModel.onSearchQueryChanged("pikachu")
            advanceTimeBy(250)
            advanceUntilIdle()

            useCase.clearExecuteCalls()

            viewModel.onSearchQueryChanged("pikachu")
            advanceTimeBy(250)
            advanceUntilIdle()

            assertFalse(useCase.executeCalls.contains("pikachu"))
        }

    @Test
    fun `search cancels previous observed query and keeps latest query result`() =
        runTest {
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", emptyList())
                    setCards("pi", listOf(card("1", "Pidgey")))
                    setCards("pikachu", listOf(card("25", "Pikachu")))
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            viewModel.onSearchQueryChanged("pi")
            advanceTimeBy(100)

            viewModel.onSearchQueryChanged("pikachu")
            advanceTimeBy(250)
            advanceUntilIdle()

            assertEquals("pikachu", viewModel.uiState.value.searchQuery)
            assertEquals(
                listOf("25"),
                viewModel.uiState.value.cards
                    .map { it.id },
            )
            assertFalse(useCase.executeCalls.contains("pi"))
            assertTrue(useCase.executeCalls.contains("pikachu"))
        }

    @Test
    fun `refresh uses current search query`() =
        runTest {
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", emptyList())
                    setCards("pikachu", listOf(card("25", "Pikachu")))
                    refreshBlock = { }
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            viewModel.onSearchQueryChanged("pikachu")
            advanceTimeBy(250)
            advanceUntilIdle()

            useCase.clearExecuteCalls()

            viewModel.refresh()
            advanceUntilIdle()

            assertTrue(useCase.executeCalls.contains("pikachu"))
        }

    @Test
    fun `manual refresh shows loading only temporarily and ends with content`() =
        runTest {
            val refreshGate = CompletableDeferred<Unit>()
            val useCase =
                FakeGetCardsUseCase().apply {
                    setCards("", listOf(card("1", "Pikachu")))
                    refreshBlock = { refreshGate.await() }
                }

            val viewModel = CardListViewModel(useCase)
            advanceUntilIdle()

            viewModel.refresh()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isLoading)
            assertEquals(
                listOf("1"),
                viewModel.uiState.value.cards
                    .map { it.id },
            )

            refreshGate.complete(Unit)
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isLoading)
            assertEquals(
                listOf("1"),
                viewModel.uiState.value.cards
                    .map { it.id },
            )
        }

    private fun card(
        id: String,
        name: String,
    ): CardBrief =
        CardBrief(
            id = id,
            localId = id,
            name = name,
            imageUrl = null,
        )
}

private class FakeGetCardsUseCase : GetCardsUseCase {
    private val flows = mutableMapOf<String, MutableStateFlow<List<CardBrief>>>()

    val executeCalls = mutableListOf<String?>()
    var refreshCalls = 0
    var refreshBlock: suspend () -> Unit = {}

    override fun execute(name: String?): Flow<List<CardBrief>> {
        executeCalls += name
        return flowFor(name)
    }

    override suspend fun refresh() {
        refreshCalls++
        refreshBlock()
    }

    fun setCards(
        query: String?,
        cards: List<CardBrief>,
    ) {
        flowFor(query).value = cards
    }

    fun clearExecuteCalls() {
        executeCalls.clear()
    }

    private fun flowFor(query: String?): MutableStateFlow<List<CardBrief>> {
        val key = query.orEmpty()
        return flows.getOrPut(key) { MutableStateFlow(emptyList()) }
    }
}
