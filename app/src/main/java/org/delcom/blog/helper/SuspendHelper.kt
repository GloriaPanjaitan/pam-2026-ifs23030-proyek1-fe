package org.delcom.blog.helper

import org.delcom.blog.network.ResponseWrapper

object SuspendHelper {
    suspend fun <T> safeApiCall(call: suspend () -> ResponseWrapper<T>): ResponseWrapper<T> {
        return try {
            call()
        } catch (e: Exception) {
            ResponseWrapper(
                status = "error",
                message = e.message ?: "Unknown error",
                data = null
            )
        }
    }
}