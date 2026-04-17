package com.neuro.collectivuschallenge.domain.usecase

import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import javax.inject.Inject

interface GetCardDetailUseCase {
    suspend fun execute(cardId: String): CardDetail
}

class GetCardDetailUseCaseImpl
    @Inject
    constructor(
        private val cardsRepository: CardsRepository,
    ) : GetCardDetailUseCase {
        override suspend fun execute(cardId: String): CardDetail = cardsRepository.getCardById(cardId)
    }
