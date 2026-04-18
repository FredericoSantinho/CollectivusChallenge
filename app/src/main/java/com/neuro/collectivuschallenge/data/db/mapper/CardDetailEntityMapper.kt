package com.neuro.collectivuschallenge.data.db.mapper

import com.neuro.collectivuschallenge.data.db.entity.CardAttackEntity
import com.neuro.collectivuschallenge.data.db.entity.CardDetailEntity
import com.neuro.collectivuschallenge.data.db.entity.CardWeaknessEntity
import com.neuro.collectivuschallenge.data.network.dto.TcgdexCardDto
import com.neuro.collectivuschallenge.domain.model.Attack
import com.neuro.collectivuschallenge.domain.model.CardDetail
import com.neuro.collectivuschallenge.domain.model.Weakness
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

fun CardDetailEntity.toDomain(): CardDetail =
    CardDetail(
        id = id,
        localId = localId,
        name = name,
        imageUrl = image,
        category = category,
        rarity = rarity,
        illustrator = illustrator,
        setName = setName,
        setId = setId,
        hp = hp,
        types = types,
        evolveFrom = evolveFrom,
        description = description,
        stage = stage,
        retreat = retreat,
        regulationMark = regulationMark,
        attacks =
            attacks.map {
                Attack(
                    name = it.name,
                    effect = it.effect,
                    damage = it.damage,
                    cost = it.cost,
                )
            },
        weaknesses =
            weaknesses.map {
                Weakness(
                    type = it.type,
                    value = it.value,
                )
            },
        updated =
            Instant
                .ofEpochMilli(updatedEpochMillis)
                .atZone(ZoneOffset.UTC),
    )

fun TcgdexCardDto.toDatabase(): CardDetailEntity =
    CardDetailEntity(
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
        attacks =
            attacks
                .orEmpty()
                .map { attack ->
                    CardAttackEntity(
                        name = attack.name,
                        effect = attack.effect,
                        damage = attack.damage,
                        cost = attack.cost.orEmpty(),
                    )
                },
        weaknesses =
            weaknesses
                .orEmpty()
                .map { weakness ->
                    CardWeaknessEntity(
                        type = weakness.type,
                        value = weakness.value,
                    )
                },
        updatedEpochMillis = ZonedDateTime.parse(updated).toInstant().toEpochMilli(),
    )