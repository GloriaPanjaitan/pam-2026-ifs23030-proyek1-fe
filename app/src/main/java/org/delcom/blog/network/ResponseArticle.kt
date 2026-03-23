package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class ResponseArticleData(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("isPublished") val isPublished: Boolean,
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("authorId") val authorId: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

data class ResponseArticleList(
    @SerializedName("articles") val articles: List<ResponseArticleData>,
    @SerializedName("pagination") val pagination: ResponseArticlePagination?
)

data class ResponseArticlePagination(
    @SerializedName("page") val page: Int,
    @SerializedName("perPage") val perPage: Int,
    @SerializedName("total") val total: Long,
    @SerializedName("totalPages") val totalPages: Int,
    @SerializedName("hasNext") val hasNext: Boolean,
    @SerializedName("hasPrev") val hasPrev: Boolean
)