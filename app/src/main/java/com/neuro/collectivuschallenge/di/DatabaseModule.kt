package com.neuro.collectivuschallenge.di

import android.content.Context
import androidx.room.Room
import com.neuro.collectivuschallenge.data.db.AppDatabase
import com.neuro.collectivuschallenge.data.db.dao.CardBriefDao
import com.neuro.collectivuschallenge.data.db.dao.CardDetailDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase =
        Room
            .databaseBuilder(
                context,
                AppDatabase::class.java,
                "collectivus_challenge.db",
            ).build()

    @Provides
    fun provideCardBriefDao(database: AppDatabase): CardBriefDao = database.cardBriefDao()

    @Provides
    fun provideCardDetailDao(database: AppDatabase): CardDetailDao = database.cardDetailDao()
}
