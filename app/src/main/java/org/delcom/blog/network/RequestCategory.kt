package org.delcom.blog.network

import com.google.gson.annotations.SerializedName

data class RequestCategory(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null
)