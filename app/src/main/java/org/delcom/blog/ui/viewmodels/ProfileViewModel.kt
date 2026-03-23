package org.delcom.blog.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.delcom.blog.network.BlogRepository
import org.delcom.blog.network.RequestUserUpdate
import org.delcom.blog.network.ResponseUserData
import javax.inject.Inject

sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
    object Idle : ProfileUIState
}

sealed interface ProfileActionUIState {
    data class Success(val message: String) : ProfileActionUIState
    data class Error(val message: String) : ProfileActionUIState
    object Loading : ProfileActionUIState
    object Idle : ProfileActionUIState
}

data class UIStateProfile(
    val profile: ProfileUIState = ProfileUIState.Idle,
    val profileAction: ProfileActionUIState = ProfileActionUIState.Idle,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: BlogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateProfile())
    val uiState = _uiState.asStateFlow()

    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.getUserMe(authToken)
                }.fold(
                    onSuccess = {
                        if (it.status == "success" && it.data != null) ProfileUIState.Success(it.data)
                        else ProfileUIState.Error(it.message)
                    },
                    onFailure = { ProfileUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profile = result)
            }
        }
    }

    fun updateProfile(authToken: String, name: String, username: String, password: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileAction = ProfileActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.putUserMe(authToken, RequestUserUpdate(name, username, password, newPassword))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") ProfileActionUIState.Success(it.message)
                        else ProfileActionUIState.Error(it.message)
                    },
                    onFailure = { ProfileActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileAction = result)
            }
        }
    }

    fun deleteProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileAction = ProfileActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.deleteUserMe(authToken)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") ProfileActionUIState.Success(it.message)
                        else ProfileActionUIState.Error(it.message)
                    },
                    onFailure = { ProfileActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileAction = result)
            }
        }
    }
}