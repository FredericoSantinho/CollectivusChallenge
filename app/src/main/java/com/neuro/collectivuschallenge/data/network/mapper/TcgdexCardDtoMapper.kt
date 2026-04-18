package com.neuro.collectivuschallenge.data.network.mapper

import com.neuro.collectivuschallenge.data.db.entity.CardBriefEntity
import com.neuro.collectivuschallenge.data.network.dto.TcgdexCardBriefDto


fun TcgdexCardBriefDto.toDatabase(): CardBriefEntity =
    CardBriefEntity(
        id = id,
        localId = localId,
        name = name,
        image = image,
    )

fun List<TcgdexCardBriefDto>.toDatabase(): List<CardBriefEntity> = map { it.toDatabase() }