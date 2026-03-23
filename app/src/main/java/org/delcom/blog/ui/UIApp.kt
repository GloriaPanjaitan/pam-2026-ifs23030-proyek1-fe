package org.delcom.blog.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.ui.screens.article.ArticleFormScreen
import org.delcom.blog.ui.screens.auth.LoginScreen
import org.delcom.blog.ui.screens.auth.RegisterScreen
import org.delcom.blog.ui.screens.blog.BlogDetailScreen
import org.delcom.blog.ui.screens.blog.BlogListScreen
import org.delcom.blog.ui.screens.category.CategoryScreen
import org.delcom.blog.ui.screens.category.CategoryFormScreen
import org.delcom.blog.ui.screens.home.HomeScreen
import org.delcom.blog.ui.screens.profile.ProfileScreen
import org.delcom.blog.ui.theme.BlackPrimary
import org.delcom.blog.ui.viewmodels.*

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun UIApp(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel,
    articleViewModel: ArticleViewModel,
    categoryViewModel: CategoryViewModel,
    commentViewModel: CommentViewModel,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = ConstHelper.Routes.AUTH_LOGIN,
            modifier = Modifier.fillMaxSize().background(BlackPrimary)
        ) {

            // Auth Login
            composable(ConstHelper.Routes.AUTH_LOGIN) {
                LoginScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel
                )
            }

            // Auth Register
            composable(ConstHelper.Routes.AUTH_REGISTER) {
                RegisterScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel
                )
            }

            // Home
            composable(ConstHelper.Routes.HOME) {
                HomeScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    profileViewModel = profileViewModel,
                    articleViewModel = articleViewModel,
                    categoryViewModel = categoryViewModel
                )
            }

            // Blog List
            composable(ConstHelper.Routes.BLOG) {
                BlogListScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    articleViewModel = articleViewModel
                )
            }

            // Profile
            composable(ConstHelper.Routes.PROFILE) {
                ProfileScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    profileViewModel = profileViewModel
                )
            }

            // Article Detail
            composable(
                route = ConstHelper.Routes.ARTICLE_DETAIL,
                arguments = listOf(navArgument("articleId") { type = NavType.StringType })
            ) { backStack ->
                val articleId = backStack.arguments?.getString("articleId") ?: ""
                BlogDetailScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    articleViewModel = articleViewModel,
                    commentViewModel = commentViewModel,
                    articleId = articleId
                )
            }

            // Article Add
            composable(ConstHelper.Routes.ARTICLE_ADD) {
                ArticleFormScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    articleViewModel = articleViewModel,
                    categoryViewModel = categoryViewModel
                )
            }

            // Article Edit
            composable(
                route = ConstHelper.Routes.ARTICLE_EDIT,
                arguments = listOf(navArgument("articleId") { type = NavType.StringType })
            ) { backStack ->
                val articleId = backStack.arguments?.getString("articleId") ?: ""
                ArticleFormScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    articleViewModel = articleViewModel,
                    categoryViewModel = categoryViewModel,
                    articleId = articleId
                )
            }

            // Category List
            composable(ConstHelper.Routes.CATEGORY) {
                CategoryScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    categoryViewModel = categoryViewModel
                )
            }

            // Category Add
            composable(ConstHelper.Routes.CATEGORY_ADD) {
                CategoryFormScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    categoryViewModel = categoryViewModel
                )
            }

            // Category Edit
            composable(
                route = ConstHelper.Routes.CATEGORY_EDIT,
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { backStack ->
                val categoryId = backStack.arguments?.getString("categoryId") ?: ""
                CategoryFormScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    categoryViewModel = categoryViewModel,
                    categoryId = categoryId
                )
            }
        }
    }
}