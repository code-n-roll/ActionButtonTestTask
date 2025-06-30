package com.karanchuk.auratesttask.repository.action.domain.model

sealed interface DomainActionType {
    data object Animate360 : DomainActionType
    data object Toast : DomainActionType
    data object ContactChooser : DomainActionType
    data object Notification : DomainActionType
}