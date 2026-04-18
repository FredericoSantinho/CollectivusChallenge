package com.neuro.collectivuschallenge.presentation.screens.card.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.neuro.collectivuschallenge.MainDispatcherRule
import com.neuro.collectivuschallenge.domain.model.Attack
import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.model.Weakness
import com.neuro.collectivuschallenge.domain.usecase.GetCardDetailUseCase
import com.neuro.collectivuschallenge.presentation.screens.card.detail.uievent.CardDetailUiEvent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class CardDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `constructor throws when cardId is missing`() {
        try {
            CardDetailViewModel(
                savedStateHandle = SavedStateHandle(),
                getCardDetailUseCase = FakeGetCardDetailUseCase(),
            )
            throw AssertionError("Expected exception was not thrown")
        } catch (exception: IllegalStateException) {
            assertEquals("cardId is required in SavedStateHandle", exception.message)
        }
    }

    @Test
    fun `init observes empty local cache and keeps initial loader while first refresh is still running`() =
        runTest {
            val refreshGate = CompletableDeferred<Unit>()
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, null)
                    refreshBlock = { refreshGate.await() }
                }

            val viewModel = createViewModel(useCase)

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isLoading)
            assertNull(state.card)
            assertNull(state.errorMessage)
            assertFalse(state.hasFinishedInitialLoad)

            refreshGate.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `init with local cached card shows cached card while refresh is still running`() =
        runTest {
            val refreshGate = CompletableDeferred<Unit>()
            val cachedCard = cardDetail(id = CARD_ID, name = "Pikachu")
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, cachedCard)
                    refreshBlock = { refreshGate.await() }
                }

            val viewModel = createViewModel(useCase)

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(CARD_ID, state.card?.id)
            assertEquals("Pikachu", state.card?.name)
            assertNull(state.errorMessage)
            assertTrue(state.hasFinishedInitialLoad)
            assertTrue(state.isLoading)

            refreshGate.complete(Unit)
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `refresh success updates card from local source`() =
        runTest {
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, null)
                    refreshBlock = {
                        setCard(CARD_ID, cardDetail(id = CARD_ID, name = "Bulbasaur"))
                    }
                }

            val viewModel = createViewModel(useCase)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertNull(state.errorMessage)
            assertTrue(state.hasFinishedInitialLoad)
            assertEquals(CARD_ID, state.card?.id)
            assertEquals("Bulbasaur", state.card?.name)
        }

    @Test
    fun `refresh failure with no local card shows error state and snackbar`() =
        runTest {
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, null)
                    refreshBlock = { }
                }

            val viewModel = createViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = { throw RuntimeException("network error") }

            viewModel.uiEvent.test {
                viewModel.retry()
                advanceUntilIdle()

                val state = viewModel.uiState.value
                assertFalse(state.isLoading)
                assertNull(state.card)
                assertEquals("Failed to load card details", state.errorMessage)
                assertTrue(state.hasFinishedInitialLoad)

                val event = awaitItem()
                assertTrue(event is CardDetailUiEvent.ShowSnackbar)
                assertEquals(
                    "Failed to load card details",
                    (event as CardDetailUiEvent.ShowSnackbar).message,
                )

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `refresh failure with local card shows offline data snackbar and keeps card`() =
        runTest {
            val cachedCard = cardDetail(id = CARD_ID, name = "Squirtle")
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, cachedCard)
                    refreshBlock = { }
                }

            val viewModel = createViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = { throw RuntimeException("network error") }

            viewModel.uiEvent.test {
                viewModel.retry()
                advanceUntilIdle()

                val state = viewModel.uiState.value
                assertFalse(state.isLoading)
                assertEquals(CARD_ID, state.card?.id)
                assertEquals("Squirtle", state.card?.name)
                assertNull(state.errorMessage)
                assertTrue(state.hasFinishedInitialLoad)

                val event = awaitItem()
                assertTrue(event is CardDetailUiEvent.ShowSnackbar)
                assertEquals(
                    "Showing offline data",
                    (event as CardDetailUiEvent.ShowSnackbar).message,
                )

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `refresh ignores transient null emission while existing card is visible`() =
        runTest {
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, cardDetail(id = CARD_ID, name = "Old Card"))
                }

            val viewModel = createViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = {
                useCase.setCard(CARD_ID, null)
                useCase.setCard(CARD_ID, cardDetail(id = CARD_ID, name = "New Card"))
            }

            viewModel.retry()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertNull(state.errorMessage)
            assertEquals(CARD_ID, state.card?.id)
            assertEquals("New Card", state.card?.name)
        }

    @Test
    fun `onBackClicked emits navigate back event`() =
        runTest {
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, cardDetail(id = CARD_ID, name = "Pikachu"))
                }

            val viewModel = createViewModel(useCase)
            advanceUntilIdle()

            viewModel.uiEvent.test {
                viewModel.onBackClicked()

                val event = awaitItem()
                assertTrue(event is CardDetailUiEvent.NavigateBack)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `retry triggers refresh and ends with updated content`() =
        runTest {
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, cardDetail(id = CARD_ID, name = "Old Card"))
                    refreshBlock = { }
                }

            val viewModel = createViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = {
                useCase.setCard(CARD_ID, cardDetail(id = CARD_ID, name = "Updated Card"))
            }

            viewModel.retry()
            advanceUntilIdle()

            assertEquals(2, useCase.refreshCalls)
            assertFalse(viewModel.uiState.value.isLoading)
            assertEquals(
                "Updated Card",
                viewModel.uiState.value.card
                    ?.name,
            )
        }

    @Test
    fun `manual retry keeps current card visible while refresh is still running`() =
        runTest {
            val refreshGate = CompletableDeferred<Unit>()
            val useCase =
                FakeGetCardDetailUseCase().apply {
                    setCard(CARD_ID, cardDetail(id = CARD_ID, name = "Pikachu"))
                    refreshBlock = { }
                }

            val viewModel = createViewModel(useCase)
            advanceUntilIdle()

            useCase.refreshBlock = { refreshGate.await() }

            viewModel.retry()
            advanceUntilIdle()

            val loadingState = viewModel.uiState.value
            assertTrue(loadingState.isLoading)
            assertEquals("Pikachu", loadingState.card?.name)
            assertNull(loadingState.errorMessage)

            refreshGate.complete(Unit)
            advanceUntilIdle()

            val finalState = viewModel.uiState.value
            assertFalse(finalState.isLoading)
            assertEquals("Pikachu", finalState.card?.name)
        }

    private fun createViewModel(useCase: GetCardDetailUseCase): CardDetailViewModel =
        CardDetailViewModel(
            savedStateHandle =
                SavedStateHandle(
                    mapOf("cardId" to CARD_ID),
                ),
            getCardDetailUseCase = useCase,
        )

    private fun cardDetail(
        id: String,
        name: String,
    ): CardDetail =
        CardDetail(
            id = id,
            localId = "001",
            name = name,
            imageUrl = "https://example.com/$id.png",
            category = "Pokemon",
            rarity = "Common",
            illustrator = "Ken Sugimori",
            setName = "Base Set",
            setId = "base1",
            hp = 60,
            types = listOf("Electric"),
            evolveFrom = null,
            description = "Sample description",
            stage = "Basic",
            retreat = 1,
            regulationMark = "G",
            attacks =
                listOf(
                    Attack(
                        name = "Thunder Shock",
                        effect = "Flip a coin",
                        damage = 20,
                        cost = listOf("Electric"),
                    ),
                ),
            weaknesses =
                listOf(
                    Weakness(
                        type = "Fighting",
                        value = "×2",
                    ),
                ),
            updated = ZonedDateTime.parse("2026-04-18T12:00:00Z"),
        )

    companion object {
        private const val CARD_ID = "xy1-1"
    }
}

private class FakeGetCardDetailUseCase : GetCardDetailUseCase {
    private val flows = mutableMapOf<String, MutableStateFlow<CardDetail?>>()

    var refreshCalls = 0
    var refreshBlock: suspend () -> Unit = {}

    override fun execute(cardId: String): Flow<CardDetail?> = flowFor(cardId)

    override suspend fun refresh(cardId: String) {
        refreshCalls++
        refreshBlock()
    }

    fun setCard(
        cardId: String,
        card: CardDetail?,
    ) {
        flowFor(cardId).value = card
    }

    private fun flowFor(cardId: String): MutableStateFlow<CardDetail?> = flows.getOrPut(cardId) { MutableStateFlow(null) }
}
