package org.delcom.blog.helper

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.delcom.blog.BuildConfig
import java.io.File

object ToolsHelper {

    fun getArticleThumbnail(articleId: String, t: String = "0"): String {
        return "${BuildConfig.BASE_URL}images/articles/${articleId}?t=${t}"
    }

    fun uriToMultipart(context: Context, uri: Uri, partName: String): MultipartBody.Part {
        val file = uriToFile(context, uri)
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    fun uriToFile(context: Context, uri: Uri): File {
        val file = File.createTempFile("upload", ".tmp", context.cacheDir)
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return file
    }
}