package org.delcom.blog.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.blog.network.RequestArticle
import org.delcom.blog.network.ResponseArticleData
import org.delcom.blog.network.ResponseArticleList
import org.delcom.blog.network.BlogRepository
import javax.inject.Inject

sealed interface ArticlesUIState {
    data class Success(val data: ResponseArticleList) : ArticlesUIState
    data class Error(val message: String) : ArticlesUIState
    object Loading : ArticlesUIState
    object Idle : ArticlesUIState
}

sealed interface ArticleUIState {
    data class Success(val data: ResponseArticleData) : ArticleUIState
    data class Error(val message: String) : ArticleUIState
    object Loading : ArticleUIState
    object Idle : ArticleUIState
}

sealed interface ArticleActionUIState {
    data class Success(val message: String) : ArticleActionUIState
    data class Error(val message: String) : ArticleActionUIState
    object Loading : ArticleActionUIState
    object Idle : ArticleActionUIState
}

data class UIStateArticle(
    val articles: ArticlesUIState = ArticlesUIState.Idle,
    val article: ArticleUIState = ArticleUIState.Idle,
    val articleAdd: ArticleActionUIState = ArticleActionUIState.Idle,
    val articleChange: ArticleActionUIState = ArticleActionUIState.Idle,
    val articleDelete: ArticleActionUIState = ArticleActionUIState.Idle,
    val articleThumbnail: ArticleActionUIState = ArticleActionUIState.Idle,
)

@HiltViewModel
class ArticleViewModel @Inject constructor(
    private val repository: BlogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateArticle())
    val uiState = _uiState.asStateFlow()

    fun getAllArticles(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(articles = ArticlesUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.getArticles(authToken) }.fold(
                    onSuccess = {
                        if (it.status == "success" && it.data != null) ArticlesUIState.Success(it.data)
                        else ArticlesUIState.Error(it.message)
                    },
                    onFailure = { ArticlesUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(articles = result)
            }
        }
    }

    fun getArticleById(authToken: String, id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(article = ArticleUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.getArticleById(authToken, id) }.fold(
                    onSuccess = {
                        if (it.status == "success" && it.data != null) ArticleUIState.Success(it.data)
                        else ArticleUIState.Error(it.message)
                    },
                    onFailure = { ArticleUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(article = result)
            }
        }
    }

    fun getArticlesByCategory(authToken: String, categoryId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(articles = ArticlesUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.getArticlesByCategory(authToken, categoryId) }.fold(
                    onSuccess = {
                        if (it.status == "success" && it.data != null)
                            ArticlesUIState.Success(ResponseArticleList(articles = it.data, pagination = null))
                        else ArticlesUIState.Error(it.message)
                    },
                    onFailure = { ArticlesUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(articles = result)
            }
        }
    }

    fun postArticle(authToken: String, title: String, content: String, categoryId: String, isPublished: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(articleAdd = ArticleActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.postArticle(authToken, RequestArticle(title, content, null, isPublished, categoryId))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") ArticleActionUIState.Success(it.message)
                        else ArticleActionUIState.Error(it.message)
                    },
                    onFailure = { ArticleActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(articleAdd = result)
            }
        }
    }

    fun putArticle(authToken: String, id: String, title: String, content: String, categoryId: String, isPublished: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(articleChange = ArticleActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.putArticle(authToken, id, RequestArticle(title, content, null, isPublished, categoryId))
                }.fold(
                    onSuccess = {
                        if (it.status == "success") ArticleActionUIState.Success(it.message)
                        else ArticleActionUIState.Error(it.message)
                    },
                    onFailure = { ArticleActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(articleChange = result)
            }
        }
    }

    fun putArticleThumbnail(authToken: String, id: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(articleThumbnail = ArticleActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.putArticleThumbnail(authToken, id, file) }.fold(
                    onSuccess = {
                        if (it.status == "success") ArticleActionUIState.Success(it.message)
                        else ArticleActionUIState.Error(it.message)
                    },
                    onFailure = { ArticleActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(articleThumbnail = result)
            }
        }
    }

    fun deleteArticle(authToken: String, id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(articleDelete = ArticleActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.deleteArticle(authToken, id) }.fold(
                    onSuccess = {
                        if (it.status == "success") ArticleActionUIState.Success(it.message)
                        else ArticleActionUIState.Error(it.message)
                    },
                    onFailure = { ArticleActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(articleDelete = result)
            }
        }
    }

    fun resetActions() {
        _uiState.update {
            it.copy(
                articleAdd = ArticleActionUIState.Idle,
                articleChange = ArticleActionUIState.Idle,
                articleDelete = ArticleActionUIState.Idle,
            )
        }
    }
}