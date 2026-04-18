package com.neuro.collectivuschallenge.domain.usecase

import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface GetCardDetailUseCase {
    fun execute(cardId: String): Flow<CardDetail?>

    suspend fun refresh(cardId: String)
}

class GetCardDetailUseCaseImpl
    @Inject
    constructor(
        private val repository: CardsRepository,
    ) : GetCardDetailUseCase {
        override fun execute(cardId: String): Flow<CardDetail?> = repository.observeCardDetail(cardId)

        override suspend fun refresh(cardId: String) {
            repository.refreshCardDetail(cardId)
        }
    }
