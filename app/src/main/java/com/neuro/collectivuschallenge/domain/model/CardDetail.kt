package com.neuro.collectivuschallenge.domain.model

import java.time.ZonedDateTime

data class CardDetail(
    val id: String,
    val localId: String,
    val name: String,
    val imageUrl: String?,
    val category: String,
    val rarity: String?,
    val illustrator: String?,
    val setName: String,
    val setId: String,
    val hp: Int?,
    val types: List<String>,
    val evolveFrom: String?,
    val description: String?,
    val stage: String?,
    val retreat: Int?,
    val regulationMark: String?,
    val attacks: List<Attack>,
    val weaknesses: List<Weakness>,
    val updated: ZonedDateTime,
)

data class Attack(
    val name: String,
    val effect: String?,
    val damage: Int?,
    val cost: List<String>,
)

data class Weakness(
    val type: String,
    val value: String,
)
