package org.delcom.blog.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.delcom.blog.network.*
import org.delcom.blog.network.*
import org.delcom.blog.prefs.AuthTokenPref
import javax.inject.Inject

sealed interface AuthUIState {
    data class Success(val data: ResponseAuthLogin) : AuthUIState
    data class Error(val message: String) : AuthUIState
    object Loading : AuthUIState
    object Idle : AuthUIState
}

sealed interface AuthActionUIState {
    data class Success(val message: String) : AuthActionUIState
    data class Error(val message: String) : AuthActionUIState
    object Loading : AuthActionUIState
    object Idle : AuthActionUIState
}

data class UIStateAuth(
    val auth: AuthUIState = AuthUIState.Idle,
    val register: AuthActionUIState = AuthActionUIState.Idle,
    val logout: AuthActionUIState = AuthActionUIState.Idle,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: BlogRepository,
    private val authTokenPref: AuthTokenPref
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateAuth())
    val uiState = _uiState.asStateFlow()

    fun loadTokenFromPreferences() {
        val authToken = authTokenPref.getAuthToken()
        val refreshToken = authTokenPref.getRefreshToken()
        _uiState.update {
            it.copy(
                auth = if (!authToken.isNullOrEmpty() && !refreshToken.isNullOrEmpty())
                    AuthUIState.Success(ResponseAuthLogin(authToken, refreshToken))
                else AuthUIState.Idle
            )
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.postLogin(RequestAuthLogin(username, password))
                }.fold(
                    onSuccess = {
                        if (it.status == "success" && it.data != null) {
                            authTokenPref.saveAuthToken(it.data.authToken)
                            authTokenPref.saveRefreshToken(it.data.refreshToken)
                            AuthUIState.Success(it.data)
                        } else AuthUIState.Error(it.message)
                    },
                    onFailure = { AuthUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(auth = result)
            }
        }
    }

    fun register(name: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(register = AuthActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.postRegister(RequestAuthRegister(name, username, password))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") AuthActionUIState.Success(it.message)
                        else AuthActionUIState.Error(it.message)
                    },
                    onFailure = { AuthActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(register = result)
            }
        }
    }

    fun logout(authToken: String) {
        viewModelScope.launch {
            authTokenPref.clearAll()
            _uiState.update { it.copy(logout = AuthActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.postLogout(RequestAuthLogout(authToken))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") AuthActionUIState.Success(it.message)
                        else AuthActionUIState.Error(it.message)
                    },
                    onFailure = { AuthActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(logout = result)
            }
        }
    }
}