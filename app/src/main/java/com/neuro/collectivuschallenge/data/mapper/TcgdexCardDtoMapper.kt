package com.neuro.collectivuschallenge.data.mapper

import com.neuro.collectivuschallenge.data.model.dto.TcgdexAttackDto
import com.neuro.collectivuschallenge.data.model.dto.TcgdexCardBriefDto
import com.neuro.collectivuschallenge.data.model.dto.TcgdexCardDto
import com.neuro.collectivuschallenge.data.model.dto.TcgdexWeaknessDto
import com.neuro.collectivuschallenge.domain.model.Attack
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.model.Weakness
import java.time.ZonedDateTime

fun TcgdexCardBriefDto.toDomain(): CardBrief =
    CardBrief(
        id = id,
        localId = localId,
        name = name,
        image = image,
    )

fun List<TcgdexCardBriefDto>.toDomain(): List<CardBrief> = map(TcgdexCardBriefDto::toDomain)

fun TcgdexCardDto.toDomain(): CardDetail =
    CardDetail(
        id = id,
        localId = localId,
        name = name,
        image = image,
        category = category,
        rarity = rarity,
        illustrator = illustrator,
        setName = set.name,
        setId = set.id,
        hp = hp,
        types = types.orEmpty(),
        evolveFrom = evolveFrom,
        description = description,
        stage = stage,
        retreat = retreat,
        regulationMark = regulationMark,
        attacks = attacks.orEmpty().map { it.toDomain() },
        weaknesses = weaknesses.orEmpty().map { it.toDomain() },
        updated = ZonedDateTime.parse(updated),
    )

fun TcgdexAttackDto.toDomain(): Attack =
    Attack(
        name = name,
        effect = effect,
        damage = damage,
        cost = cost.orEmpty(),
    )

fun TcgdexWeaknessDto.toDomain(): Weakness =
    Weakness(
        type = type,
        value = value,
    )
