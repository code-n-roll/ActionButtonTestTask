package com.karanchuk.auratesttask.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.google.gson.Gson
import com.karanchuk.auratesttask.repository.action.ActionApi
import com.karanchuk.auratesttask.repository.action.ActionRepository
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
        gson: Gson,
        dataStore: DataStore<Preferences>,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): ActionRepository {
        return ActionRepository.create(
            actionApi = actionApi,
            gson = gson,
            dataStore = dataStore,
            ioDispatcher = ioDispatcher
        )
    }
}