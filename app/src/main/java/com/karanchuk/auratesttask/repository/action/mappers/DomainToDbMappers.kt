package com.karanchuk.auratesttask.repository.action.mappers

import com.karanchuk.auratesttask.repository.action.domain.model.DomainActionType

fun DomainActionType.toDbActionType(): String {
    return when (this) {
        DomainActionType.Animate360 -> "animation"
        DomainActionType.Toast -> "toast"
        DomainActionType.ContactChooser -> "call"
        DomainActionType.Notification -> "notification"
    }
}