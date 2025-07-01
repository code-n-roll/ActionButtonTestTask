package com.karanchuk.auratesttask.repository.action.domain.model

sealed interface DomainActionType {

    val typeName: String

    data object Animate360 : DomainActionType { override val typeName: String = "Animate360" }
    data object Toast : DomainActionType { override val typeName: String = "Toast" }
    data object ContactChooser : DomainActionType { override val typeName: String = "ContactChooser" }
    data object Notification : DomainActionType { override val typeName: String = "Notification" }
    data object Unknown : DomainActionType { override val typeName: String = "Unknown" }

    companion object {
        fun fromString(value: String?): DomainActionType {
            return when (value?.trim()) {
                Animate360.typeName -> Animate360
                Toast.typeName -> Toast
                ContactChooser.typeName -> ContactChooser
                Notification.typeName -> Notification
                else -> Unknown
            }
        }
    }
}

fun String.toDomainActionType(): DomainActionType {
    return DomainActionType.fromString(this)
}