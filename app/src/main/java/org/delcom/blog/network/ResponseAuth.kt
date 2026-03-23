package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class ResponseAuthLogin(
    @SerializedName("authToken") val authToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)