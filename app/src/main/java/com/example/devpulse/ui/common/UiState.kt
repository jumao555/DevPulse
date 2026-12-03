package com.example.devpulse.ui.common

// <out T> 中的 out 表示“协变”：允许不包含具体数据的 Loading
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}