package com.karanchuk.auratesttask.repository.action.domain

import com.karanchuk.auratesttask.di.IoDispatcher
import com.karanchuk.auratesttask.repository.action.ActionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface SaveActionUsedUseCase {

    suspend fun invoke(id: Int)

    companion object {
        fun create(
            actionRepository: ActionRepository,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): SaveActionUsedUseCase {
            return SaveActionUsedUseCaseImpl(
                actionRepository = actionRepository,
                ioDispatcher = ioDispatcher,
            )
        }
    }
}

@Singleton
internal class SaveActionUsedUseCaseImpl @Inject constructor(
    private val actionRepository: ActionRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SaveActionUsedUseCase {

    override suspend fun invoke(id: Int) {
        withContext(ioDispatcher) {
            actionRepository.updateActionLastUsed(id)
        }
    }
}