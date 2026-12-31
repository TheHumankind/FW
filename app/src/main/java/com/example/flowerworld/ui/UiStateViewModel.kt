package com.example.flowerworld.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val StopTimeoutMillis = 5_000L

/**
 * The UI state of a [viewModel] that is derived from repository flows. It is collected only while a screen shows it
 * (and a little longer, so a rotation does not restart it); [initialState] is shown until the first value arrives.
 */
fun <UiState> Flow<UiState>.stateInViewModel(viewModel: ViewModel, initialState: UiState): StateFlow<UiState> =
    stateIn(viewModel.viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), initialState)

/** Base for a ViewModel that owns one [UiState] and changes it only from inside. */
abstract class UiStateViewModel<UiState>(initialState: UiState) : ViewModel() {
    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    protected val currentState: UiState
        get() = _uiState.value

    protected fun updateState(transform: UiState.() -> UiState) = _uiState.update { it.transform() }
}
