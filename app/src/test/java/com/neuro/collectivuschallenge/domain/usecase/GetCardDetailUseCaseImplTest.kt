package com.neuro.collectivuschallenge.domain.usecase

import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetCardDetailUseCaseImplTest {
    private lateinit var repository: CardsRepository
    private lateinit var useCase: GetCardDetailUseCaseImpl

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetCardDetailUseCaseImpl(repository)
    }

    @Test
    fun `execute delegates to repository and returns same flow`() {
        val cardId = "card-123"
        val expectedFlow: Flow<CardDetail?> = flowOf(null)

        every { repository.observeCardDetail(cardId) } returns expectedFlow

        val result = useCase.execute(cardId)

        assertSame(expectedFlow, result)
        verify(exactly = 1) {
            repository.observeCardDetail(cardId)
        }
        confirmVerified(repository)
    }

    @Test
    fun `refresh delegates to repository`() =
        runTest {
            val cardId = "card-123"

            coEvery { repository.refreshCardDetail(cardId) } returns Unit

            useCase.refresh(cardId)

            coVerify(exactly = 1) {
                repository.refreshCardDetail(cardId)
            }
            confirmVerified(repository)
        }

    @Test
    fun `refresh propagates exception from repository`() =
        runTest {
            val cardId = "card-123"

            coEvery { repository.refreshCardDetail(cardId) } throws IllegalStateException("boom")

            try {
                useCase.refresh(cardId)
                throw AssertionError("Expected IllegalStateException")
            } catch (expected: IllegalStateException) {
                coVerify(exactly = 1) {
                    repository.refreshCardDetail(cardId)
                }
            }
        }
}
