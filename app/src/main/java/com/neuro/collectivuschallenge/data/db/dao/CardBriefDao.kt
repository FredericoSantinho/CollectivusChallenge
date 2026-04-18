package com.neuro.collectivuschallenge.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.neuro.collectivuschallenge.data.db.entity.CardBriefEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardBriefDao {
    @Query(
        """
        SELECT * 
        FROM card_briefs
        WHERE (:query IS NULL OR :query = '' OR name LIKE '%' || :query || '%')
        ORDER BY name ASC
        """,
    )
    fun observeCards(query: String?): Flow<List<CardBriefEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<CardBriefEntity>)

    @Query("DELETE FROM card_briefs")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(cards: List<CardBriefEntity>) {
        clearAll()
        insertAll(cards)
    }

    @Query("SELECT COUNT(*) FROM card_briefs")
    suspend fun count(): Int
}
