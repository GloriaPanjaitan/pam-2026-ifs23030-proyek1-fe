package org.delcom.blog.ui.screens.blog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.ui.components.BottomNavBar
import org.delcom.blog.ui.screens.home.ArticleCard
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlogListScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    articleViewModel: ArticleViewModel
) {
    val authState by authViewModel.uiState.collectAsState()
    val articleState by articleViewModel.uiState.collectAsState()

    val authToken = remember(authState.auth) {
        (authState.auth as? AuthUIState.Success)?.data?.authToken ?: ""
    }

    LaunchedEffect(authToken) {
        if (authToken.isNotEmpty()) articleViewModel.getAllArticles(authToken)
    }

    Scaffold(
        containerColor = BlackPrimary,
        topBar = {
            TopAppBar(
                title = { Text("All Articles", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackSecondary)
            )
        },
        bottomBar = {
            BottomNavBar(currentRoute = ConstHelper.Routes.BLOG, navController = navController)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(ConstHelper.Routes.ARTICLE_ADD) },
                containerColor = Gold, contentColor = BlackPrimary, shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Add Article")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            when (val state = articleState.articles) {
                is ArticlesUIState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Gold)
                    }
                }
                is ArticlesUIState.Success -> {
                    if (state.data.articles.isEmpty()) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(80.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Article, null, tint = TextHint, modifier = Modifier.size(64.dp))
                                    Spacer(Modifier.height(12.dp))
                                    Text("No articles yet", color = TextHint, fontSize = 16.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Tap + to create your first article", color = TextHint, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(state.data.articles) { article ->
                            ArticleCard(
                                article = article,
                                authToken = authToken,
                                onClick = { navController.navigate(ConstHelper.Routes.articleDetail(article.id)) }
                            )
                        }
                    }
                }
                is ArticlesUIState.Error -> item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text(state.message, color = ErrorRed)
                    }
                }
                else -> {}
            }
        }
    }
}