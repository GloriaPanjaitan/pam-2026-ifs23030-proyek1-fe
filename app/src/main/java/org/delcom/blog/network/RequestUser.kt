package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class RequestUserUpdate(
    @SerializedName("name") val name: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("newPassword") val newPassword: String
)