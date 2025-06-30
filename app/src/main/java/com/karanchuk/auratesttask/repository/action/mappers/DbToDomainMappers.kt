package com.karanchuk.auratesttask.repository.action.mappers

import com.karanchuk.auratesttask.repository.action.db.DbAction
import com.karanchuk.auratesttask.repository.action.domain.model.DomainAction
import com.karanchuk.auratesttask.repository.action.domain.model.toDomainActionType

fun List<DbAction>.toDomainActionList(): List<DomainAction> {
    return map { it.toDomainAction() }
}

private fun DbAction.toDomainAction(): DomainAction {
    return DomainAction(
        id = id,
        type = domainType.toDomainActionType(),
        enabled = enabled,
        priority = priority,
        validDays = validDays,
        coolDown = coolDownDurationMs,
        lastUsed = lastUsedTimestampMs,
    )
}