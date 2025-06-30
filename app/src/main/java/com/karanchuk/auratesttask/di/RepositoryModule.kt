package com.karanchuk.auratesttask.di

import com.karanchuk.auratesttask.repository.action.ActionApi
import com.karanchuk.auratesttask.repository.action.ActionRepository
import com.karanchuk.auratesttask.repository.action.db.ActionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
class RepositoryModule {

    @Provides
    fun providesActionRepository(
        actionApi: ActionApi,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
        actionDao: ActionDao,
    ): ActionRepository {
        return ActionRepository.create(
            actionApi = actionApi,
            ioDispatcher = ioDispatcher,
            actionDao = actionDao,
        )
    }
}