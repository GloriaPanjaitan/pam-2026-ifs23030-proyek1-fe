package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class ResponseWrapper<T>(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T? = null
)