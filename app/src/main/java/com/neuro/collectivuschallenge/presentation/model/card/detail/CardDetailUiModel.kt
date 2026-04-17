package com.neuro.collectivuschallenge.presentation.model.card.detail

data class CardDetailUiModel(
    val id: String,
    val localId: String,
    val name: String,
    val imageUrl: String?,
    val category: String,
    val rarity: String?,
    val illustrator: String?,
    val setName: String,
    val setId: String,
    val hp: String?,
    val types: List<String>,
    val evolveFrom: String?,
    val description: String?,
    val stage: String?,
    val retreat: String?,
    val regulationMark: String?,
    val attacks: List<CardAttackUiModel>,
    val weaknesses: List<CardAttributeUiModel>,
    val updated: String,
)

data class CardAttackUiModel(
    val name: String,
    val effect: String?,
    val damageText: String?,
    val cost: List<String>,
)

data class CardAttributeUiModel(
    val type: String,
    val value: String,
)
