package com.karanchuk.auratesttask.repository.action.domain.model

import java.time.DayOfWeek

data class DomainAction(
    val id: Int,
    val type: DomainActionType?,
    val enabled: Boolean,
    val priority: Int,
    val validDays: List<DayOfWeek>,
    val coolDown: Long,
    val lastUsed: Long,
)