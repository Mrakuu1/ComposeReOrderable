package com.mrakuu.compose.demo.mvi

/**
 * MVI triad marker interfaces.
 *
 *  [UiState]  — immutable snapshot; drives recomposition.
 *  [UiIntent] — user / system actions entering the ViewModel.
 *  [UiEffect] — one-shot side-effects (navigation, snackbar …).
 */
interface UiState
interface UiIntent
interface UiEffect
