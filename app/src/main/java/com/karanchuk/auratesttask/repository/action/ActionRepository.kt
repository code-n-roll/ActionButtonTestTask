package com.karanchuk.auratesttask.repository.action

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.karanchuk.auratesttask.di.ACTION_STORAGE_KEY_ACTIONS
import com.karanchuk.auratesttask.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface ActionRepository {

    suspend fun fetchActions()

    fun observeActions(): Result<Flow<List<DomainAction>>>

    companion object {
        fun create(
            actionApi: ActionApi,
            gson: Gson,
            dataStore: DataStore<Preferences>,
            ioDispatcher: CoroutineDispatcher,
        ): ActionRepositoryImpl {
            return ActionRepositoryImpl(
                actionApi = actionApi,
                store = dataStore,
                gson = gson,
                ioDispatcher = ioDispatcher
            )
        }
    }
}

@Singleton
class ActionRepositoryImpl @Inject constructor(
    private val actionApi: ActionApi,
    private val store: DataStore<Preferences>,
    private val gson: Gson,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ActionRepository {

    private val typeToken = object : TypeToken<List<DbAction>>() {}.type

    override fun observeActions(): Result<Flow<List<DomainAction>>> {
        return runCatching {
            store.data.map { preferences ->
                val json = preferences[stringPreferencesKey(ACTION_STORAGE_KEY_ACTIONS)] ?: return@map null
                val dbActions: List<DbAction> = gson.fromJson(json, typeToken)
                dbActions.toDomainActionList()
            }.filterNotNull()
        }
    }

    override suspend fun fetchActions() {
        withContext(ioDispatcher) {
            val apiActions = actionApi.getButtonToActionConfig()
            val dbActions = apiActions.toDbActionList()
            val json = gson.toJson(dbActions, typeToken)
            store.edit {
                it[stringPreferencesKey(ACTION_STORAGE_KEY_ACTIONS)] = json
            }
        }
    }
}