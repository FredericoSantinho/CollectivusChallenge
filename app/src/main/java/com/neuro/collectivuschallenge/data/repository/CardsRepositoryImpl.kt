package com.neuro.collectivuschallenge.data.repository

import com.neuro.collectivuschallenge.data.db.dao.CardBriefDao
import com.neuro.collectivuschallenge.data.db.dao.CardDetailDao
import com.neuro.collectivuschallenge.data.db.mapper.toDatabase
import com.neuro.collectivuschallenge.data.db.mapper.toDomain
import com.neuro.collectivuschallenge.data.network.api.TcgdexApi
import com.neuro.collectivuschallenge.data.network.mapper.toDatabase
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CardsRepositoryImpl
    @Inject
    constructor(
        private val api: TcgdexApi,
        private val cardBriefDao: CardBriefDao,
        private val cardDetailDao: CardDetailDao,
    ) : CardsRepository {
        override fun observeCards(name: String?): Flow<List<CardBrief>> =
            cardBriefDao
                .observeCards(name)
                .map { it.toDomain() }

        override suspend fun refreshCards() {
            val remoteCards =
                api.getCards(
                    name = null,
                    page = null,
                    itemsPerPage = null,
                )

            cardBriefDao.replaceAll(remoteCards.toDatabase())
        }

        override fun observeCardDetail(id: String): Flow<CardDetail?> =
            cardDetailDao
                .observeCardDetail(id)
                .map { it?.toDomain() }

        override suspend fun refreshCardDetail(id: String) {
            val remoteCard = api.getCardById(id)
            cardDetailDao.insert(remoteCard.toDatabase())
        }
    }
