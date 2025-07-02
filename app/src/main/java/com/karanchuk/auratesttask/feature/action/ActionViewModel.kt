package com.karanchuk.auratesttask.feature.action

import android.os.Bundle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karanchuk.auratesttask.ActionScreenDestinationArgs
import com.karanchuk.auratesttask.common.NetworkConnectivityObserver
import com.karanchuk.auratesttask.repository.action.ActionRepository
import com.karanchuk.auratesttask.repository.action.domain.GetActionUseCase
import com.karanchuk.auratesttask.repository.action.domain.SaveActionUsedUseCase
import com.karanchuk.auratesttask.repository.action.domain.model.DomainAction
import com.karanchuk.auratesttask.repository.action.domain.model.DomainActionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface ActionUiEvent {
    data object ButtonClicked : ActionUiEvent
    data object ActionCompleted : ActionUiEvent
    data class ArgumentsReceived(val bundle: Bundle?) : ActionUiEvent
}

data class ActionUiState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
)

data class ActionState(
    val actions: List<DomainAction> = emptyList(),
    val isOnline: Boolean = false,
    val currentAction: DomainAction? = null,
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
    private val getActionUseCase: GetActionUseCase,
    private val saveActionUsedUseCase: SaveActionUsedUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver,
): ViewModel() {

    private val _uiState = MutableStateFlow(ActionUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<ActionEffect>(capacity = Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val _state = MutableStateFlow(ActionState())

    init {
        observeState()
        observeNetwork()
        observeActions()
    }

    private fun observeState() {
        viewModelScope.launch {
            _state.collectLatest { state ->
                if (state.isOnline && state.actions.isEmpty()) {
                    loadConfig()
                }
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkConnectivityObserver.isOnline
                .collectLatest { online ->
                    _state.update {
                        it.copy(isOnline = online)
                    }
                }
        }
    }

    private fun loadConfig() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false)}
            runCatching {
                actionRepository.fetchActions()
            }.onSuccess {
                _uiState.update { it.copy(isLoading = false, isError = false)}
            }.onFailure {
                Timber.e(it)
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

    private fun handleArguments(arguments: Bundle?) {
        val isOpenContactChooser = arguments?.getBoolean(ActionScreenDestinationArgs.IS_OPEN_CONTACT_CHOOSER) ?: false
        if (isOpenContactChooser) {
            _effects.trySend(ActionEffect.ShowContactChooser)
        }
    }

    private fun onButtonClick() = viewModelScope.launch {
//        _effects.trySend(ActionEffect.ShowNotification)
//        _effects.trySend(ActionEffect.ShowContactChooser)
//        _effects.trySend(ActionEffect.ShowToast)
//        _effects.trySend(ActionEffect.Animate360)

//        return@launch

        val currentAction = getActionUseCase.invoke(
            actions = _state.value.actions,
            isOnline = _state.value.isOnline
        )
        _state.update { it.copy(currentAction = currentAction) }

        when (currentAction?.type) {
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
            DomainActionType.Unknown -> {

            }
            null -> {

            }
        }
    }

    private fun onActionCompleted() = viewModelScope.launch {
        val currentActionId = _state.value.currentAction?.id
        currentActionId?.let {
            saveActionUsedUseCase.invoke(it)
        }
        _state.update { it.copy(currentAction = null) }
    }

    fun reduce(event: ActionUiEvent) {
        when (event) {
            ActionUiEvent.ButtonClicked -> onButtonClick()
            ActionUiEvent.ActionCompleted -> onActionCompleted()
            is ActionUiEvent.ArgumentsReceived -> handleArguments(event.bundle)
        }
    }
}