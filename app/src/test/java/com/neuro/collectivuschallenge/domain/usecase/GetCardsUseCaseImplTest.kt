package com.neuro.collectivuschallenge.domain.usecase

import app.cash.turbine.test
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetCardsUseCaseImplTest {
    private lateinit var repository: CardsRepository
    private lateinit var useCase: GetCardsUseCaseImpl

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetCardsUseCaseImpl(repository)
    }

    @Test
    fun `execute delegates to repository with provided name`() =
        runTest {
            val name = "Pika"

            every { repository.observeCards(name) } returns flowOf(emptyList())

            useCase.execute(name).test {
                assertEquals(emptyList<CardBrief>(), awaitItem())
                awaitComplete()
            }

            verify(exactly = 1) { repository.observeCards(name) }
            confirmVerified(repository)
        }

    @Test
    fun `execute delegates to repository with null when no name is provided`() =
        runTest {
            every { repository.observeCards(null) } returns flowOf(emptyList())

            useCase.execute().test {
                assertEquals(emptyList<CardBrief>(), awaitItem())
                awaitComplete()
            }

            verify(exactly = 1) { repository.observeCards(null) }
            confirmVerified(repository)
        }

    @Test
    fun `execute filters out cards named Unown`() =
        runTest {
            val input =
                listOf(
                    card(id = "1", name = "Pikachu"),
                    card(id = "2", name = "Unown"),
                    card(id = "3", name = "Charizard"),
                )

            every { repository.observeCards(null) } returns flowOf(input)

            useCase.execute().test {
                assertEquals(
                    listOf(
                        card(id = "1", name = "Pikachu"),
                        card(id = "3", name = "Charizard"),
                    ),
                    awaitItem(),
                )
                awaitComplete()
            }

            verify(exactly = 1) { repository.observeCards(null) }
            confirmVerified(repository)
        }

    @Test
    fun `execute removes duplicate cards by id keeping first occurrence`() =
        runTest {
            val first = card(id = "1", name = "Pikachu")
            val duplicateSameId = card(id = "1", name = "Raichu")
            val other = card(id = "2", name = "Bulbasaur")

            every { repository.observeCards(null) } returns
                flowOf(
                    listOf(
                        first,
                        duplicateSameId,
                        other,
                    ),
                )

            useCase.execute().test {
                assertEquals(
                    listOf(first, other),
                    awaitItem(),
                )
                awaitComplete()
            }

            verify(exactly = 1) { repository.observeCards(null) }
            confirmVerified(repository)
        }

    @Test
    fun `execute filters Unown before distinct by id`() =
        runTest {
            val unown = card(id = "1", name = "Unown")
            val validSameId = card(id = "1", name = "Pikachu")
            val other = card(id = "2", name = "Squirtle")

            every { repository.observeCards(null) } returns flowOf(listOf(unown, validSameId, other))

            useCase.execute().test {
                assertEquals(
                    listOf(validSameId, other),
                    awaitItem(),
                )
                awaitComplete()
            }

            verify(exactly = 1) { repository.observeCards(null) }
            confirmVerified(repository)
        }

    @Test
    fun `execute returns empty list when repository emits only Unown`() =
        runTest {
            val input =
                listOf(
                    card(id = "1", name = "Unown"),
                    card(id = "1", name = "Unown"),
                )

            every { repository.observeCards(null) } returns flowOf(input)

            useCase.execute().test {
                assertEquals(emptyList<CardBrief>(), awaitItem())
                awaitComplete()
            }

            verify(exactly = 1) { repository.observeCards(null) }
            confirmVerified(repository)
        }

    @Test
    fun `refresh delegates to repository`() =
        runTest {
            coEvery { repository.refreshCards() } returns Unit

            useCase.refresh()

            coVerify(exactly = 1) { repository.refreshCards() }
            confirmVerified(repository)
        }

    @Test(expected = IllegalStateException::class)
    fun `refresh propagates repository exception`() =
        runTest {
            coEvery { repository.refreshCards() } throws IllegalStateException("refresh failed")

            useCase.refresh()
        }

    private fun card(
        id: String,
        name: String,
    ): CardBrief =
        CardBrief(
            id = id,
            name = name,
            imageUrl = "https://example.com/$id.png",
            localId = "local-$id",
        )
}
