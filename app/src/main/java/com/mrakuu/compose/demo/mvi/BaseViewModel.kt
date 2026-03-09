package com.mrakuu.compose.demo.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Generic MVI ViewModel.
 * Subclasses provide [initialState] and implement [handleIntent].
 */
abstract class BaseViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()
    protected val currentState: S get() = _state.value
    protected fun setState(reducer: S.() -> S) { _state.value = currentState.reducer() }

    private val _effect = Channel<E>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()
    protected fun sendEffect(e: E) { viewModelScope.launch { _effect.send(e) } }

    fun onIntent(intent: I) { viewModelScope.launch { handleIntent(intent) } }
    protected abstract suspend fun handleIntent(intent: I)
}
