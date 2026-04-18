package com.neuro.collectivuschallenge.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "card_details")
data class CardDetailEntity(
    @PrimaryKey
    val id: String,
    val localId: String,
    val name: String,
    val image: String?,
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
    val attacks: List<CardAttackEntity>,
    val weaknesses: List<CardWeaknessEntity>,
    val updatedEpochMillis: Long,
)

@Serializable
data class CardAttackEntity(
    val name: String,
    val effect: String?,
    val damage: Int?,
    val cost: List<String>,
)

@Serializable
data class CardWeaknessEntity(
    val type: String,
    val value: String,
)
