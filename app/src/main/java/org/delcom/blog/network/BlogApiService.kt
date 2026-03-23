package org.delcom.blog.network

import okhttp3.MultipartBody
import retrofit2.http.*

interface BlogApiService {

    // Auth
    @POST("auth/register")
    suspend fun postRegister(@Body request: RequestAuthRegister): ResponseWrapper<Map<String, String>?>

    @POST("auth/login")
    suspend fun postLogin(@Body request: RequestAuthLogin): ResponseWrapper<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(@Body request: RequestAuthLogout): ResponseWrapper<String?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(@Body request: RequestAuthRefreshToken): ResponseWrapper<ResponseAuthLogin?>

    // Users
    @GET("users/me")
    suspend fun getUserMe(@Header("Authorization") authToken: String): ResponseWrapper<ResponseUserData?>

    @PUT("users/me")
    suspend fun putUserMe(
        @Header("Authorization") authToken: String,
        @Body request: RequestUserUpdate
    ): ResponseWrapper<String?>

    @DELETE("users/me")
    suspend fun deleteUserMe(@Header("Authorization") authToken: String): ResponseWrapper<String?>

    // Categories
    @GET("categories")
    suspend fun getCategories(@Header("Authorization") authToken: String): ResponseWrapper<List<ResponseCategoryData>?>

    @GET("categories/{id}")
    suspend fun getCategoryById(
        @Header("Authorization") authToken: String,
        @Path("id") id: String
    ): ResponseWrapper<ResponseCategoryData?>

    @POST("categories")
    suspend fun postCategory(
        @Header("Authorization") authToken: String,
        @Body request: RequestCategory
    ): ResponseWrapper<String?>

    @PUT("categories/{id}")
    suspend fun putCategory(
        @Header("Authorization") authToken: String,
        @Path("id") id: String,
        @Body request: RequestCategory
    ): ResponseWrapper<String?>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(
        @Header("Authorization") authToken: String,
        @Path("id") id: String
    ): ResponseWrapper<String?>

    // Articles
    @GET("articles")
    suspend fun getArticles(@Header("Authorization") authToken: String): ResponseWrapper<ResponseArticleList?>

    @GET("articles/{id}")
    suspend fun getArticleById(
        @Header("Authorization") authToken: String,
        @Path("id") id: String
    ): ResponseWrapper<ResponseArticleData?>

    @GET("articles/category/{categoryId}")
    suspend fun getArticlesByCategory(
        @Header("Authorization") authToken: String,
        @Path("categoryId") categoryId: String
    ): ResponseWrapper<List<ResponseArticleData>?>

    @POST("articles")
    suspend fun postArticle(
        @Header("Authorization") authToken: String,
        @Body request: RequestArticle
    ): ResponseWrapper<String?>

    @PUT("articles/{id}")
    suspend fun putArticle(
        @Header("Authorization") authToken: String,
        @Path("id") id: String,
        @Body request: RequestArticle
    ): ResponseWrapper<String?>

    @Multipart
    @PUT("articles/{id}/thumbnail")
    suspend fun putArticleThumbnail(
        @Header("Authorization") authToken: String,
        @Path("id") id: String,
        @Part file: MultipartBody.Part
    ): ResponseWrapper<String?>

    @DELETE("articles/{id}")
    suspend fun deleteArticle(
        @Header("Authorization") authToken: String,
        @Path("id") id: String
    ): ResponseWrapper<String?>

    // Comments
    @GET("comments/article/{articleId}")
    suspend fun getCommentsByArticle(
        @Header("Authorization") authToken: String,
        @Path("articleId") articleId: String
    ): ResponseWrapper<List<ResponseCommentData>?>

    @POST("comments")
    suspend fun postComment(
        @Header("Authorization") authToken: String,
        @Body request: RequestComment
    ): ResponseWrapper<String?>

    @PUT("comments/{id}")
    suspend fun putComment(
        @Header("Authorization") authToken: String,
        @Path("id") id: String,
        @Body request: RequestComment
    ): ResponseWrapper<String?>

    @DELETE("comments/{id}")
    suspend fun deleteComment(
        @Header("Authorization") authToken: String,
        @Path("id") id: String
    ): ResponseWrapper<String?>
}