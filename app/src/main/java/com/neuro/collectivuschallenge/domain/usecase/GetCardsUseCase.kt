package com.neuro.collectivuschallenge.domain.usecase

import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface GetCardsUseCase {
    fun execute(name: String? = null): Flow<List<CardBrief>>

    suspend fun refresh()
}

class GetCardsUseCaseImpl
    @Inject
    constructor(
        private val repository: CardsRepository,
    ) : GetCardsUseCase {
        override fun execute(name: String?): Flow<List<CardBrief>> =
            repository
                .observeCards(name)
                .map { cards ->
                    cards
                        .filter { it.name != "Unown" }
                        .distinctBy { it.id }
                }

        override suspend fun refresh() {
            repository.refreshCards()
        }
    }
