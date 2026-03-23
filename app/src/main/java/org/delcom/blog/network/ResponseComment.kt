package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class ResponseCommentData(
    @SerializedName("id") val id: String,
    @SerializedName("content") val content: String,
    @SerializedName("articleId") val articleId: String,
    @SerializedName("authorId") val authorId: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)