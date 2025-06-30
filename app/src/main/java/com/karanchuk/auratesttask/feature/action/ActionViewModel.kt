package com.karanchuk.auratesttask.feature.action

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karanchuk.auratesttask.common.NetworkConnectivityObserver
import com.karanchuk.auratesttask.repository.action.ActionRepository
import com.karanchuk.auratesttask.repository.action.DomainAction
import com.karanchuk.auratesttask.repository.action.DomainActionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject

data class ActionUiState(
    val isOnline: Boolean = false,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
)

data class ActionState(
    val actions: List<DomainAction> = emptyList(),
)

sealed interface ActionEffect {
    data object Animate360 : ActionEffect
    data object ShowToast : ActionEffect
    data object ShowContactChooser : ActionEffect
    data object ShowNotification : ActionEffect
}

@HiltViewModel
class ActionViewModel @Inject constructor(
    private val actionRepository: ActionRepository,
    private val networkConnectivityObserver: NetworkConnectivityObserver,
): ViewModel() {

    private val _uiState = MutableStateFlow(ActionUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<ActionEffect>()
    val effects = _effects.receiveAsFlow()

    private val _state = MutableStateFlow(ActionState())

    init {
        observeNetwork()
        observeActions()
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkConnectivityObserver.isOnline
                .collectLatest { online ->
                    _uiState.update {
                        it.copy(isOnline = online)
                    }
                    if (online && _state.value.actions.isEmpty()) {
                        loadConfig()
                    }
                }
        }
    }

    private fun loadConfig() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true)}
            runCatching {
                actionRepository.fetchActions()
            }.onSuccess {
                _uiState.update { it.copy(isLoading = false, isError = false)}
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, isError = true)}
            }
        }
    }

    private fun observeActions() {
        viewModelScope.launch {
            actionRepository.observeActions()
                .onFailure {
                    // TODO: throw and handle error
//                    Timber.e(it)
//                    _effects.send(ActionEffect.ShowToast)
                }
                .onSuccess {
                    it.collect { actions ->
                        _state.update { it.copy(actions = actions) }
                    }
                }
        }
    }

    fun onButtonClick() = viewModelScope.launch {
//        _effects.send(ActionEffect.ShowNotification) // DONE
//        _effects.send(ActionEffect.ShowContactChooser)
//        _effects.send(ActionEffect.ShowToast) // DONE
//        _effects.send(ActionEffect.Animate360) // DONE

//        return@launch

        if (_state.value.actions.isEmpty()) {
            return@launch
            // TODO
//            _effects.send(ActionEffect.ShowToast(""))
        }

        val targetAction = _state.map {
            it.actions.filter { action -> action.enabled }
        }.map {
            val maxPriority = it.maxBy { action -> action.priority }
            val topItems = it
                .filter { it.priority == maxPriority.priority }

                // check online status here before choosing from possible shuffled to maximize chance on to perform action
                .filter { if (it.type is DomainActionType.Toast) uiState.value.isOnline else true }

            when {
                topItems.size == 1 -> topItems.firstOrNull()
                topItems.size >= 2 -> topItems.shuffled().firstOrNull()
                else -> null
            }
        }
            .filterNotNull()
            .filter { action ->
                action.validDays
                    .map { DayOfWeek.of(it + 1) }
                    .any { dayOfWeek ->
                        dayOfWeek == DayOfWeek.of(LocalDate.now().dayOfWeek.value)
                    }
            }.firstOrNull()

        when (targetAction?.type) {
            DomainActionType.Animate360 -> {
                _effects.send(ActionEffect.Animate360)
            }
            DomainActionType.ContactChooser -> {
                _effects.send(ActionEffect.ShowContactChooser)
            }
            DomainActionType.Notification -> {
                _effects.send(ActionEffect.ShowNotification)
            }
            DomainActionType.Toast -> {
                _effects.send(ActionEffect.ShowToast)
            }
            null -> {

            }
        }
    }
}