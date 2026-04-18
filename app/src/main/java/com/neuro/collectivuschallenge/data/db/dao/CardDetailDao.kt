package com.neuro.collectivuschallenge.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neuro.collectivuschallenge.data.db.entity.CardDetailEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDetailDao {
    @Query("SELECT * FROM card_details WHERE id = :id LIMIT 1")
    fun observeCardDetail(id: String): Flow<CardDetailEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: CardDetailEntity)
}
