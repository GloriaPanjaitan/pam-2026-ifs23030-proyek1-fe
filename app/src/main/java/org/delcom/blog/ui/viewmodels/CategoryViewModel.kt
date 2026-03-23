package org.delcom.blog.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.delcom.blog.network.RequestCategory
import org.delcom.blog.network.ResponseCategoryData
import org.delcom.blog.network.BlogRepository
import javax.inject.Inject

sealed interface CategoriesUIState {
    data class Success(val data: List<ResponseCategoryData>) : CategoriesUIState
    data class Error(val message: String) : CategoriesUIState
    object Loading : CategoriesUIState
    object Idle : CategoriesUIState
}

sealed interface CategoryActionUIState {
    data class Success(val message: String) : CategoryActionUIState
    data class Error(val message: String) : CategoryActionUIState
    object Loading : CategoryActionUIState
    object Idle : CategoryActionUIState
}

data class UIStateCategory(
    val categories: CategoriesUIState = CategoriesUIState.Idle,
    val categoryAdd: CategoryActionUIState = CategoryActionUIState.Idle,
    val categoryChange: CategoryActionUIState = CategoryActionUIState.Idle,
    val categoryDelete: CategoryActionUIState = CategoryActionUIState.Idle,
)

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repository: BlogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateCategory())
    val uiState = _uiState.asStateFlow()

    fun getAllCategories(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(categories = CategoriesUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.getCategories(authToken) }.fold(
                    onSuccess = {
                        if (it.status == "success" && it.data != null) CategoriesUIState.Success(it.data)
                        else CategoriesUIState.Error(it.message)
                    },
                    onFailure = { CategoriesUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(categories = result)
            }
        }
    }

    fun postCategory(authToken: String, name: String, description: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(categoryAdd = CategoryActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.postCategory(authToken, RequestCategory(name, description))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") CategoryActionUIState.Success(it.message)
                        else CategoryActionUIState.Error(it.message)
                    },
                    onFailure = { CategoryActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(categoryAdd = result)
            }
        }
    }

    fun putCategory(authToken: String, id: String, name: String, description: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(categoryChange = CategoryActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.putCategory(authToken, id, RequestCategory(name, description))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") CategoryActionUIState.Success(it.message)
                        else CategoryActionUIState.Error(it.message)
                    },
                    onFailure = { CategoryActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(categoryChange = result)
            }
        }
    }

    fun deleteCategory(authToken: String, id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(categoryDelete = CategoryActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.deleteCategory(authToken, id) }.fold(
                    onSuccess = {
                        if (it.status == "success") CategoryActionUIState.Success(it.message)
                        else CategoryActionUIState.Error(it.message)
                    },
                    onFailure = { CategoryActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(categoryDelete = result)
            }
        }
    }

    fun resetActions() {
        _uiState.update {
            it.copy(
                categoryAdd = CategoryActionUIState.Idle,
                categoryChange = CategoryActionUIState.Idle,
                categoryDelete = CategoryActionUIState.Idle,
            )
        }
    }
}