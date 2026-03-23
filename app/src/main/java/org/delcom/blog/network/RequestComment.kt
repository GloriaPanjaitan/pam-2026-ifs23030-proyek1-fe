package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class RequestComment(
    @SerializedName("content") val content: String,
    @SerializedName("articleId") val articleId: String
)