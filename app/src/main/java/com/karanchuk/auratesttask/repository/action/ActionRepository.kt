package com.karanchuk.auratesttask.repository.action

import com.karanchuk.auratesttask.di.IoDispatcher
import com.karanchuk.auratesttask.repository.action.api.ActionService
import com.karanchuk.auratesttask.repository.action.db.ActionDao
import com.karanchuk.auratesttask.repository.action.domain.model.DomainAction
import com.karanchuk.auratesttask.repository.action.mappers.toDbActionList
import com.karanchuk.auratesttask.repository.action.mappers.toDomainActionList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface ActionRepository {

    suspend fun fetchActions()

    fun observeActions(): Flow<List<DomainAction>>

    suspend fun updateActionLastUsed(id: Int)

    companion object {
        internal fun create(
            actionService: ActionService,
            ioDispatcher: CoroutineDispatcher,
            actionDao: ActionDao,
        ): ActionRepositoryImpl {
            return ActionRepositoryImpl(
                actionService = actionService,
                ioDispatcher = ioDispatcher,
                actionDao = actionDao,
            )
        }
    }
}

@Singleton
internal class ActionRepositoryImpl @Inject constructor(
    private val actionService: ActionService,
    private val actionDao: ActionDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ActionRepository {

    override fun observeActions(): Flow<List<DomainAction>> {
        return actionDao.observeActions().map {
            it.toDomainActionList()
        }
    }

    override suspend fun fetchActions() {
        withContext(ioDispatcher) {
            val apiActions = actionService.getButtonToActionConfig()
            val oldDbActions = actionDao.getActions()
            val newDbActions = apiActions.toDbActionList(
                existingDbActionMap = oldDbActions.associateBy { it.apiType }
            )
            actionDao.insertActions(newDbActions)
        }
    }

    override suspend fun updateActionLastUsed(id: Int) {
        withContext(ioDispatcher) {
            actionDao.updateActionLastUsed(
                id = id,
                lastUsed = System.currentTimeMillis()
            )
        }
    }
}