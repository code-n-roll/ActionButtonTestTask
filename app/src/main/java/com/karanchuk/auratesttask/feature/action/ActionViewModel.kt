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

    private val _effects = Channel<ActionEffect>(capacity = Channel.BUFFERED)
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
                .collect { actions ->
                    _state.update { it.copy(actions = actions) }
                }
        }
    }

    fun onShowContactChooser() {
        _effects.trySend(ActionEffect.ShowContactChooser)
    }

    fun onButtonClick() = viewModelScope.launch {
//        _effects.trySend(ActionEffect.ShowNotification)
//        _effects.trySend(ActionEffect.ShowContactChooser)
//        _effects.trySend(ActionEffect.ShowToast)
//        _effects.trySend(ActionEffect.Animate360)

//        return@launch

        if (_state.value.actions.isEmpty()) {
            return@launch
            // TODO
//            _effects.trySend(ActionEffect.ShowToast(""))
        }

        val targetAction = _state.value.actions
            .filter { it.enabled }
            .filter { action ->
                action.validDays
                    .any { dayOfWeek -> dayOfWeek == DayOfWeek.of(LocalDate.now().dayOfWeek.value) }
            }.filter { action ->
                val diff = System.currentTimeMillis() - action.lastUsed
//                Timber.tag("karanchuk").d("diff: $diff, coolDown: ${action.coolDown}, lastUsed: ${action.lastUsed}, isCooldown: ${diff <= action.coolDown}")
                diff > action.coolDown
            }
            .takeIf { it.isNotEmpty() }
            ?.let { actions ->
                val maxPriority = actions.maxBy { action -> action.priority }.priority
                val topActions = actions
                    .filter { it.priority == maxPriority }
                    .filter { if (it.type is DomainActionType.Toast) uiState.value.isOnline else true }

                when {
                    topActions.size == 1 -> topActions.firstOrNull()
                    topActions.size >= 2 -> topActions.shuffled().firstOrNull()
                    else -> null
                }
            }

        targetAction?.type?.let {
            actionRepository.updateActionLastUsed(it)
        }

        when (targetAction?.type) {
            DomainActionType.Animate360 -> {
                _effects.trySend(ActionEffect.Animate360)
            }
            DomainActionType.ContactChooser -> {
                _effects.trySend(ActionEffect.ShowContactChooser)
            }
            DomainActionType.Notification -> {
                _effects.trySend(ActionEffect.ShowNotification)
            }
            DomainActionType.Toast -> {
                _effects.trySend(ActionEffect.ShowToast)
            }
            null -> {

            }
        }
    }
}