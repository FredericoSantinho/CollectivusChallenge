package com.neuro.collectivuschallenge.data.db.converter

import androidx.room.TypeConverter
import com.neuro.collectivuschallenge.data.db.entity.CardAttackEntity
import com.neuro.collectivuschallenge.data.db.entity.CardWeaknessEntity
import kotlinx.serialization.json.Json

class CardDetailTypeConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = json.decodeFromString(value)

    @TypeConverter
    fun fromAttackList(value: List<CardAttackEntity>): String = json.encodeToString(value)

    @TypeConverter
    fun toAttackList(value: String): List<CardAttackEntity> = json.decodeFromString(value)

    @TypeConverter
    fun fromWeaknessList(value: List<CardWeaknessEntity>): String = json.encodeToString(value)

    @TypeConverter
    fun toWeaknessList(value: String): List<CardWeaknessEntity> = json.decodeFromString(value)
}
