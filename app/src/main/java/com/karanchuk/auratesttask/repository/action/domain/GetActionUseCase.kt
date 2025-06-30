package com.karanchuk.auratesttask.repository.action.domain

import com.karanchuk.auratesttask.repository.action.ActionRepository
import com.karanchuk.auratesttask.repository.action.domain.model.DomainAction
import com.karanchuk.auratesttask.repository.action.domain.model.DomainActionType
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

interface GetActionUseCase {

    suspend fun invoke(
        actions: List<DomainAction>,
        isOnline: Boolean,
    ): DomainAction?

    companion object {
        fun create(
            actionRepository: ActionRepository,
        ): GetActionUseCase {
            return GetActionUseCaseImpl(actionRepository)
        }
    }
}

@Singleton
internal class GetActionUseCaseImpl @Inject constructor(
    private val actionRepository: ActionRepository,
) : GetActionUseCase {

    override suspend fun invoke(actions: List<DomainAction>, isOnline: Boolean,): DomainAction? {
        if (actions.isEmpty()) {
            return null
        }

        val targetAction = actions
            .filter { it.enabled }
            .filter { action ->
                action.validDays
                    .any { dayOfWeek -> dayOfWeek == DayOfWeek.of(LocalDate.now().dayOfWeek.value) }
            }.filter { action ->
                val elapsedTimeFromLastUsed = System.currentTimeMillis() - action.lastUsed
//                Timber.tag("karanchuk").d("elapsedTimeFromLastUsed: $elapsedTimeFromLastUsed, coolDown: ${action.coolDown}, lastUsed: ${action.lastUsed}, isCooldown: ${elapsedTimeFromLastUsed <= action.coolDown}")
                elapsedTimeFromLastUsed > action.coolDown
            }
            .takeIf { it.isNotEmpty() }
            ?.let { actions ->
                val maxPriority = actions.maxBy { action -> action.priority }.priority
                val topActions = actions
                    .filter { it.priority == maxPriority }
                    .filter { if (it.type is DomainActionType.Toast) isOnline else true }

                when {
                    topActions.size == 1 -> topActions.firstOrNull()
                    topActions.size >= 2 -> topActions.shuffled().firstOrNull()
                    else -> null
                }
            }

        targetAction?.id?.let {
            actionRepository.updateActionLastUsed(it)
        }

        return targetAction
    }
}