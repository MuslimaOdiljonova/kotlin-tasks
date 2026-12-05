package uz.ttpu.githubusers.ui

import uz.ttpu.githubusers.data.User

sealed class UiState {
    data object Loading : UiState()
    data class Success(val users: List<User>) : UiState()
    data class Error(val message: String) : UiState()
}
