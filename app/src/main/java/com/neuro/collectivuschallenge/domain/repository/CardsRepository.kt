package com.neuro.collectivuschallenge.domain.repository

import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.model.CardDetail
import kotlinx.coroutines.flow.Flow

interface CardsRepository {
    fun observeCards(name: String? = null): Flow<List<CardBrief>>

    suspend fun refreshCards()

    fun observeCardDetail(id: String): Flow<CardDetail?>

    suspend fun refreshCardDetail(id: String)
}
