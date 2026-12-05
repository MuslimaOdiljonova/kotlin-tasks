package uz.ttpu.githubusers.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uz.ttpu.githubusers.data.ApiInstance
import uz.ttpu.githubusers.data.ApiResult
import uz.ttpu.githubusers.data.GitHubService
import uz.ttpu.githubusers.data.User
import uz.ttpu.githubusers.data.safeApiCall

class UsersViewModel : ViewModel() {

    private val service = ApiInstance.createService(GitHubService::class.java)

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    // Details of the tapped user (id and avatarUrl)
    private val _selected = MutableStateFlow<User?>(null)
    val selected: StateFlow<User?> = _selected

    // How many times Retry failed
    private val _tries = MutableStateFlow(0)
    val tries: StateFlow<Int> = _tries

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            when (val result = safeApiCall { service.users(perPage = 5) }) {
                is ApiResult.Success -> {
                    _tries.value = 0
                    _state.value = UiState.Success(result.data)
                }
                is ApiResult.NetworkError -> _state.value = UiState.Error("No network")
                is ApiResult.HttpError -> _state.value = UiState.Error("Server error: ${result.code}")
            }
        }
    }

    fun retry() {
        _tries.value += 1
        load()
    }

    fun openUser(login: String) {
        viewModelScope.launch {
            when (val result = safeApiCall { service.user(login) }) {
                is ApiResult.Success -> _selected.value = result.data
                is ApiResult.NetworkError -> _state.value = UiState.Error("No network")
                is ApiResult.HttpError -> _state.value = UiState.Error("Server error: ${result.code}")
            }
        }
    }
}
