package com.karanchuk.auratesttask.di

import com.karanchuk.auratesttask.repository.action.ActionRepository
import com.karanchuk.auratesttask.repository.action.domain.GetActionUseCase
import com.karanchuk.auratesttask.repository.action.domain.GetActionUseCaseImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
class UseCaseModule {

    @Provides
    fun providesFindActionUseCase(
        actionRepository: ActionRepository,
    ): GetActionUseCase {
        return GetActionUseCaseImpl(
            actionRepository = actionRepository,
        )
    }
}