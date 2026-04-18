package com.neuro.collectivuschallenge.data.db.mapper

import com.neuro.collectivuschallenge.data.db.entity.CardBriefEntity
import com.neuro.collectivuschallenge.domain.model.CardBrief

fun CardBriefEntity.toDomain(): CardBrief =
    CardBrief(
        id = id,
        localId = localId,
        name = name,
        imageUrl = image,
    )

fun List<CardBriefEntity>.toDomain(): List<CardBrief> = map { it.toDomain() }
