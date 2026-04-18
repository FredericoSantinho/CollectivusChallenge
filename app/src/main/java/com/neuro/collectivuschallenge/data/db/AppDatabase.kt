package com.neuro.collectivuschallenge.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.neuro.collectivuschallenge.data.db.converter.CardDetailTypeConverters
import com.neuro.collectivuschallenge.data.db.dao.CardBriefDao
import com.neuro.collectivuschallenge.data.db.dao.CardDetailDao
import com.neuro.collectivuschallenge.data.db.entity.CardBriefEntity
import com.neuro.collectivuschallenge.data.db.entity.CardDetailEntity

@Database(
    entities = [
        CardBriefEntity::class,
        CardDetailEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(CardDetailTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardBriefDao(): CardBriefDao

    abstract fun cardDetailDao(): CardDetailDao
}
