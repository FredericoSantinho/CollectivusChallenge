package com.neuro.collectivuschallenge.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "card_briefs")
data class CardBriefEntity(
    @PrimaryKey
    val id: String,
    val localId: String,
    val name: String,
    val image: String?,
)
