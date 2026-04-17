package com.neuro.collectivuschallenge.domain.usecase

import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import javax.inject.Inject

interface GetCardsUseCase {
    suspend fun execute(
        name: String? = null,
        page: Int? = null,
        itemsPerPage: Int? = null,
    ): List<CardBrief>
}

class GetCardUseCaseImpl
    @Inject
    constructor(
        private val repository: CardsRepository,
    ) : GetCardsUseCase {
        override suspend fun execute(
            name: String?,
            page: Int?,
            itemsPerPage: Int?,
        ): List<CardBrief> =
            repository
                .getCards(name, page, itemsPerPage)
                .filter { it.name != "Unown" }
                .distinctBy { it.id }
    }
