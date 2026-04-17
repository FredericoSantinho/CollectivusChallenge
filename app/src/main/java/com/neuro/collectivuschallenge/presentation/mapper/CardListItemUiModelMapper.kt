package com.neuro.collectivuschallenge.presentation.mapper

import com.neuro.collectivuschallenge.domain.model.Attack
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.model.Weakness
import com.neuro.collectivuschallenge.presentation.mapper.util.ImageQuality
import com.neuro.collectivuschallenge.presentation.mapper.util.buildImageUrl
import com.neuro.collectivuschallenge.presentation.model.CardAttackUiModel
import com.neuro.collectivuschallenge.presentation.model.CardAttributeUiModel
import com.neuro.collectivuschallenge.presentation.model.CardBriefListItemUiModel
import com.neuro.collectivuschallenge.presentation.model.CardDetailUiModel
import com.neuro.collectivuschallenge.presentation.util.toRelativeTime

fun CardBrief.toPresentation(): CardBriefListItemUiModel =
    CardBriefListItemUiModel(
        id = id,
        localId = localId,
        name = name,
        imageUrl = buildImageUrl(image, ImageQuality.LOW),
    )

fun CardDetail.toPresentation(): CardDetailUiModel =
    CardDetailUiModel(
        id = id,
        localId = localId,
        name = name,
        imageUrl = buildImageUrl(image, ImageQuality.HIGH),
        category = category,
        rarity = rarity,
        illustrator = illustrator,
        setName = setName,
        setId = setId,
        hp = hp?.toString(),
        types = types,
        evolveFrom = evolveFrom,
        description = description,
        stage = stage,
        retreat = retreat?.toString(),
        regulationMark = regulationMark,
        attacks = attacks.map { it.toPresentation() },
        weaknesses = weaknesses.map { it.toPresentation() },
        updated = updated.toRelativeTime(),
    )

fun Attack.toPresentation(): CardAttackUiModel =
    CardAttackUiModel(
        name = name,
        effect = effect,
        damageText = damage?.toString(),
        cost = cost,
    )

fun Weakness.toPresentation(): CardAttributeUiModel =
    CardAttributeUiModel(
        type = type,
        value = value,
    )
