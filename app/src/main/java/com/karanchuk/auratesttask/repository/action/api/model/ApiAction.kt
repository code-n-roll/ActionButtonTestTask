package com.karanchuk.auratesttask.repository.action.api.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class ApiAction(
    val type: String,
    val enabled: Boolean,
    val priority: Int,
    @SerializedName("valid_days")
    val validDays: List<Int>,
    @SerializedName("cool_down")
    val coolDown: Long,
)