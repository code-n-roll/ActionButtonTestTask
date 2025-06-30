package com.karanchuk.auratesttask.repository.action

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.google.gson.annotations.SerializedName
import com.karanchuk.auratesttask.repository.action.db.ActionConverter
import retrofit2.http.GET
import java.time.DayOfWeek

data class ApiAction(
    val type: String,
    val enabled: Boolean,
    val priority: Int,
    @SerializedName("valid_days")
    val validDays: List<Int>,
    @SerializedName("cool_down")
    val coolDown: Long,
)

@Entity(
    tableName = "action_table",
)
@TypeConverters(ActionConverter::class)
data class DbAction(
    @PrimaryKey val type: String,
    val enabled: Boolean,
    val priority: Int,
    val validDays: List<DayOfWeek>,
    val coolDown: Long,
    val lastUsed: Long = 0,
)

data class DomainAction(
    val type: DomainActionType?,
    val enabled: Boolean,
    val priority: Int,
    val validDays: List<DayOfWeek>,
    val coolDown: Long,
    val lastUsed: Long,
)

sealed interface DomainActionType {
    data object Animate360 : DomainActionType
    data object Toast : DomainActionType
    data object ContactChooser : DomainActionType
    data object Notification : DomainActionType
}

fun DomainActionType.toDbActionType(): String {
    return when (this) {
        DomainActionType.Animate360 -> "animation"
        DomainActionType.Toast -> "toast"
        DomainActionType.ContactChooser -> "call"
        DomainActionType.Notification -> "notification"
    }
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

fun List<ApiAction>.toDbActionList(): List<DbAction> {
    return map { it.toDbAction() }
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

fun List<DbAction>.toDomainActionList(): List<DomainAction> {
    return map { it.toDomainAction() }
}

interface ActionApi {

    @GET("butto_to_action_config.json")
    suspend fun getButtonToActionConfig(): List<ApiAction>
}