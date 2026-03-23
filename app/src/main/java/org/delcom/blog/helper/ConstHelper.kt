package org.delcom.blog.helper

object ConstHelper {
    object Routes {
        const val AUTH_LOGIN = "auth/login"
        const val AUTH_REGISTER = "auth/register"
        const val HOME = "home"
        const val BLOG = "blog"
        const val PROFILE = "profile"
        const val ARTICLE_DETAIL = "article/{articleId}"
        const val ARTICLE_ADD = "article/add"
        const val ARTICLE_EDIT = "article/{articleId}/edit"
        const val CATEGORY = "category"
        const val CATEGORY_ADD = "category/add"
        const val CATEGORY_EDIT = "category/{categoryId}/edit"

        fun articleDetail(id: String) = "article/$id"
        fun articleEdit(id: String) = "article/$id/edit"
        fun categoryEdit(id: String) = "category/$id/edit"
    }
}