package com.neuro.collectivuschallenge.di

import com.neuro.collectivuschallenge.domain.usecase.GetCardDetailUseCase
import com.neuro.collectivuschallenge.domain.usecase.GetCardDetailUseCaseImpl
import com.neuro.collectivuschallenge.domain.usecase.GetCardsUseCase
import com.neuro.collectivuschallenge.domain.usecase.GetCardsUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UseCaseModule {
    @Binds
    @Singleton
    abstract fun bindGetCardsUseCase(getCardUseCaseImpl: GetCardsUseCaseImpl): GetCardsUseCase

    @Binds
    @Singleton
    abstract fun bindGetCardDetailUseCase(getCardDetailUseCaseImpl: GetCardDetailUseCaseImpl): GetCardDetailUseCase
}
