package com.karanchuk.auratesttask.repository.action.mappers

import com.karanchuk.auratesttask.repository.action.api.model.ApiAction
import com.karanchuk.auratesttask.repository.action.db.DbAction
import java.time.DayOfWeek

fun List<ApiAction>.toDbActionList(): List<DbAction> {
    return map { it.toDbAction() }
}

fun ApiAction.toDbAction(): DbAction {
    return DbAction(
        type = type,
        enabled = enabled,
        priority = priority,
        validDays = validDays.map { DayOfWeek.of(it + 1) },
        coolDown = coolDown,
    )
}