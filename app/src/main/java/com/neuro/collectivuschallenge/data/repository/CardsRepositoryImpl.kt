package com.neuro.collectivuschallenge.data.repository

import com.neuro.collectivuschallenge.data.mapper.toDomain
import com.neuro.collectivuschallenge.data.network.api.TcgdexApi
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import javax.inject.Inject

class CardsRepositoryImpl
    @Inject
    constructor(
        private val api: TcgdexApi,
    ) : CardsRepository {
        override suspend fun getCards(
            name: String?,
            page: Int?,
            itemsPerPage: Int?,
        ): List<CardBrief> =
            api
                .getCards(
                    name = name,
                    page = page,
                    itemsPerPage = itemsPerPage,
                ).toDomain()

        override suspend fun getCardById(id: String): CardDetail = api.getCardById(id).toDomain()
    }
