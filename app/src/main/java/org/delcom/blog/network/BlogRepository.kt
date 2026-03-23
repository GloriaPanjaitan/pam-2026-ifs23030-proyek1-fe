package org.delcom.blog.network

import okhttp3.MultipartBody
import org.delcom.blog.helper.SuspendHelper

class BlogRepository(private val api: BlogApiService) {

    // 🔥 FIX UTAMA: normalisasi token
    private fun bearer(token: String): String {
        return "Bearer ${token.removePrefix("Bearer ").trim()}"
    }

    // Auth
    suspend fun postRegister(request: RequestAuthRegister) =
        SuspendHelper.safeApiCall { api.postRegister(request) }

    suspend fun postLogin(request: RequestAuthLogin) =
        SuspendHelper.safeApiCall { api.postLogin(request) }

    suspend fun postLogout(request: RequestAuthLogout) =
        SuspendHelper.safeApiCall { api.postLogout(request) }

    suspend fun postRefreshToken(request: RequestAuthRefreshToken) =
        SuspendHelper.safeApiCall { api.postRefreshToken(request) }

    // Users
    suspend fun getUserMe(authToken: String) =
        SuspendHelper.safeApiCall { api.getUserMe(bearer(authToken)) }

    suspend fun putUserMe(authToken: String, request: RequestUserUpdate) =
        SuspendHelper.safeApiCall { api.putUserMe(bearer(authToken), request) }

    suspend fun deleteUserMe(authToken: String) =
        SuspendHelper.safeApiCall { api.deleteUserMe(bearer(authToken)) }

    // Categories
    suspend fun getCategories(authToken: String) =
        SuspendHelper.safeApiCall { api.getCategories(bearer(authToken)) }

    suspend fun getCategoryById(authToken: String, id: String) =
        SuspendHelper.safeApiCall { api.getCategoryById(bearer(authToken), id) }

    suspend fun postCategory(authToken: String, request: RequestCategory) =
        SuspendHelper.safeApiCall { api.postCategory(bearer(authToken), request) }

    suspend fun putCategory(authToken: String, id: String, request: RequestCategory) =
        SuspendHelper.safeApiCall { api.putCategory(bearer(authToken), id, request) }

    suspend fun deleteCategory(authToken: String, id: String) =
        SuspendHelper.safeApiCall { api.deleteCategory(bearer(authToken), id) }

    // Articles
    suspend fun getArticles(authToken: String) =
        SuspendHelper.safeApiCall { api.getArticles(bearer(authToken)) }

    suspend fun getArticleById(authToken: String, id: String) =
        SuspendHelper.safeApiCall { api.getArticleById(bearer(authToken), id) }

    suspend fun getArticlesByCategory(authToken: String, categoryId: String) =
        SuspendHelper.safeApiCall { api.getArticlesByCategory(bearer(authToken), categoryId) }

    suspend fun postArticle(authToken: String, request: RequestArticle) =
        SuspendHelper.safeApiCall { api.postArticle(bearer(authToken), request) }

    suspend fun putArticle(authToken: String, id: String, request: RequestArticle) =
        SuspendHelper.safeApiCall { api.putArticle(bearer(authToken), id, request) }

    suspend fun putArticleThumbnail(authToken: String, id: String, file: MultipartBody.Part) =
        SuspendHelper.safeApiCall { api.putArticleThumbnail(bearer(authToken), id, file) }

    suspend fun deleteArticle(authToken: String, id: String) =
        SuspendHelper.safeApiCall { api.deleteArticle(bearer(authToken), id) }

    // Comments
    suspend fun getCommentsByArticle(authToken: String, articleId: String) =
        SuspendHelper.safeApiCall { api.getCommentsByArticle(bearer(authToken), articleId) }

    suspend fun postComment(authToken: String, request: RequestComment) =
        SuspendHelper.safeApiCall { api.postComment(bearer(authToken), request) }

    suspend fun putComment(authToken: String, id: String, request: RequestComment) =
        SuspendHelper.safeApiCall { api.putComment(bearer(authToken), id, request) }

    suspend fun deleteComment(authToken: String, id: String) =
        SuspendHelper.safeApiCall { api.deleteComment(bearer(authToken), id) }
}