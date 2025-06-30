package com.karanchuk.auratesttask.repository.action.api

import com.karanchuk.auratesttask.repository.action.api.model.ApiAction
import retrofit2.http.GET

interface ActionService {

    @GET("butto_to_action_config.json")
    suspend fun getButtonToActionConfig(): List<ApiAction>
}