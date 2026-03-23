package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class RequestArticle(
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("isPublished") val isPublished: Boolean = false,
    @SerializedName("categoryId") val categoryId: String
)
