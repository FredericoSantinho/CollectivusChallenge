package com.neuro.collectivuschallenge.di

import com.neuro.collectivuschallenge.data.repository.CardsRepositoryImpl
import com.neuro.collectivuschallenge.domain.repository.CardsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindCardsRepository(cardsRepositoryImpl: CardsRepositoryImpl): CardsRepository
}
