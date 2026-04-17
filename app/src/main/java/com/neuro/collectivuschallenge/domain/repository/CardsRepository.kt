package com.neuro.collectivuschallenge.domain.repository

import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.model.CardDetail

interface CardsRepository {
    suspend fun getCards(
        name: String? = null,
        page: Int? = null,
        itemsPerPage: Int? = null,
    ): List<CardBrief>

    suspend fun getCardById(id: String): CardDetail
}
