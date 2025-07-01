package com.karanchuk.auratesttask.di

import com.karanchuk.auratesttask.repository.action.ActionRepository
import com.karanchuk.auratesttask.repository.action.domain.GetActionUseCase
import com.karanchuk.auratesttask.repository.action.domain.SaveActionUsedUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
class UseCaseModule {

    @Provides
    fun providesGetActionUseCase(
    ): GetActionUseCase {
        return GetActionUseCase.create()
    }

    @Provides
    fun providesSaveActionUsedUseCase(
        actionRepository: ActionRepository,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): SaveActionUsedUseCase {
        return SaveActionUsedUseCase.create(
            actionRepository = actionRepository,
            ioDispatcher = ioDispatcher,
        )
    }
}