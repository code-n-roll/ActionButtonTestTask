package com.karanchuk.auratesttask.repository.action.mappers

import com.karanchuk.auratesttask.repository.action.api.model.ApiAction
import com.karanchuk.auratesttask.repository.action.db.DbAction
import com.karanchuk.auratesttask.repository.action.domain.model.DomainActionType
import java.time.DayOfWeek

enum class ApiActionType(private val typeName: String) {
    ANIMATION("animation"),
    TOAST("toast"),
    CALL("call"),
    NOTIFICATION("notification"),
    UNKNOWN("unknown");

    companion object {
        fun fromString(value: String?): ApiActionType {
            return entries.find { it.typeName.equals(value, ignoreCase = true) } ?: UNKNOWN
        }
    }
}

fun List<ApiAction>.toDbActionList(existingDbActionMap: Map<String, DbAction?>): List<DbAction> {
    return map { it.toDbAction(existingDbActionMap) }
}

private fun ApiAction.toDbAction(existingDbActionMap: Map<String, DbAction?>): DbAction {
    val domainType = type.toApiActionType().toDomainActionType()
    val existingDbEntry = existingDbActionMap[type]

    return DbAction(
        id = existingDbEntry?.id ?: 0,
        apiType = type,
        domainType = domainType.typeName,
        enabled = enabled,
        priority = priority,
        validDays = validDays.map { DayOfWeek.of(it + 1) },
        coolDownDurationMs = coolDown,
        lastUsedTimestampMs = existingDbEntry?.lastUsedTimestampMs ?: 0,
    )
}

private fun String.toApiActionType(): ApiActionType {
    return ApiActionType.fromString(this)
}

private fun ApiActionType.toDomainActionType(): DomainActionType {
    return when (this) {
        ApiActionType.ANIMATION -> DomainActionType.Animate360
        ApiActionType.TOAST -> DomainActionType.Toast
        ApiActionType.CALL -> DomainActionType.ContactChooser
        ApiActionType.NOTIFICATION -> DomainActionType.Notification
        else -> DomainActionType.Unknown
    }
}