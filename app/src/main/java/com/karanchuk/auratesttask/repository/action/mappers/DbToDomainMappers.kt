package com.karanchuk.auratesttask.repository.action.mappers

import com.karanchuk.auratesttask.repository.action.db.DbAction
import com.karanchuk.auratesttask.repository.action.domain.model.DomainAction
import com.karanchuk.auratesttask.repository.action.domain.model.DomainActionType

fun List<DbAction>.toDomainActionList(): List<DomainAction> {
    return map { it.toDomainAction() }
}

fun DbAction.toDomainAction(): DomainAction {
    return DomainAction(
        type = type.toDomainActionType(),
        enabled = enabled,
        priority = priority,
        validDays = validDays,
        coolDown = coolDown,
        lastUsed = lastUsed,
    )
}

fun String.toDomainActionType(): DomainActionType? {
    return when (this) {
        "animation" -> DomainActionType.Animate360
        "toast" -> DomainActionType.Toast
        "call" -> DomainActionType.ContactChooser
        "notification" -> DomainActionType.Notification
        else -> null
    }
}