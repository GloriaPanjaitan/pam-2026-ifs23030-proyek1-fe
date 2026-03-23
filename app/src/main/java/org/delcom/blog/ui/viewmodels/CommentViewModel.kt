package org.delcom.blog.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.delcom.blog.network.BlogRepository
import org.delcom.blog.network.RequestComment
import org.delcom.blog.network.ResponseCommentData
import javax.inject.Inject

sealed interface CommentsUIState {
    data class Success(val data: List<ResponseCommentData>) : CommentsUIState
    data class Error(val message: String) : CommentsUIState
    object Loading : CommentsUIState
    object Idle : CommentsUIState
}

sealed interface CommentActionUIState {
    data class Success(val message: String) : CommentActionUIState
    data class Error(val message: String) : CommentActionUIState
    object Loading : CommentActionUIState
    object Idle : CommentActionUIState
}

data class UIStateComment(
    val comments: CommentsUIState = CommentsUIState.Idle,
    val commentAdd: CommentActionUIState = CommentActionUIState.Idle,
    val commentChange: CommentActionUIState = CommentActionUIState.Idle,
    val commentDelete: CommentActionUIState = CommentActionUIState.Idle,
)

@HiltViewModel
class CommentViewModel @Inject constructor(
    private val repository: BlogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateComment())
    val uiState = _uiState.asStateFlow()

    fun getCommentsByArticle(authToken: String, articleId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(comments = CommentsUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.getCommentsByArticle(authToken, articleId) }.fold(
                    onSuccess = {
                        if (it.status == "success" && it.data != null) CommentsUIState.Success(it.data)
                        else CommentsUIState.Error(it.message)
                    },
                    onFailure = { CommentsUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(comments = result)
            }
        }
    }

    fun postComment(authToken: String, content: String, articleId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(commentAdd = CommentActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.postComment(authToken, RequestComment(content, articleId))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") CommentActionUIState.Success(it.message)
                        else CommentActionUIState.Error(it.message)
                    },
                    onFailure = { CommentActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(commentAdd = result)
            }
        }
    }

    fun deleteComment(authToken: String, id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(commentDelete = CommentActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.deleteComment(authToken, id) }.fold(
                    onSuccess = {
                        if (it.status == "success") CommentActionUIState.Success(it.message)
                        else CommentActionUIState.Error(it.message)
                    },
                    onFailure = { CommentActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(commentDelete = result)
            }
        }
    }
}