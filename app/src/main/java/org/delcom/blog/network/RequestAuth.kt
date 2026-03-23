package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class RequestAuthLogin(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class RequestAuthRegister(
    @SerializedName("name") val name: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class RequestAuthLogout(
    @SerializedName("authToken") val authToken: String
)

data class RequestAuthRefreshToken(
    @SerializedName("authToken") val authToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)
