package org.delcom.blog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.blog.ui.UIApp
import org.delcom.blog.ui.theme.BlogTheme
import org.delcom.blog.ui.viewmodels.*

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val profileViewModel: ProfileViewModel by viewModels()
    private val articleViewModel: ArticleViewModel by viewModels()
    private val categoryViewModel: CategoryViewModel by viewModels()
    private val commentViewModel: CommentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        authViewModel.loadTokenFromPreferences()
        setContent {
            BlogTheme {
                UIApp(
                    authViewModel = authViewModel,
                    profileViewModel = profileViewModel,
                    articleViewModel = articleViewModel,
                    categoryViewModel = categoryViewModel,
                    commentViewModel = commentViewModel
                )
            }
        }
    }
}