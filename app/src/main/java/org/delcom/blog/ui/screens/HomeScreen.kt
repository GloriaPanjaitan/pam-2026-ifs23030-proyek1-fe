package org.delcom.blog.ui.screens.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.helper.ToolsHelper
import org.delcom.blog.network.ResponseArticleData
import org.delcom.blog.network.ResponseCategoryData
import org.delcom.blog.ui.components.BottomNavBar
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@Composable
fun HomeScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel,
    articleViewModel: ArticleViewModel,
    categoryViewModel: CategoryViewModel
) {
    val authState by authViewModel.uiState.collectAsState()
    val articleState by articleViewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()

    val authToken = remember(authState.auth) {
        (authState.auth as? AuthUIState.Success)?.data?.authToken ?: ""
    }

    // 🔥 FIX DI SINI
    val bearerToken = remember(authToken) {
        if (authToken.isNotEmpty()) "Bearer $authToken" else ""
    }

    LaunchedEffect(bearerToken) {
        if (bearerToken.isNotEmpty()) {
            articleViewModel.getAllArticles(bearerToken)
            categoryViewModel.getAllCategories(bearerToken)
            profileViewModel.getProfile(bearerToken)
        } else {
            navController.navigate(ConstHelper.Routes.AUTH_LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        containerColor = BlackPrimary,
        bottomBar = {
            BottomNavBar(
                currentRoute = ConstHelper.Routes.HOME,
                navController = navController
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(ConstHelper.Routes.ARTICLE_ADD) },
                containerColor = Gold,
                contentColor = BlackPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Add Article")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            item {
                HomeHeader(
                    profileState = profileState,
                    articleCount = (articleState.articles as? ArticlesUIState.Success)?.data?.articles?.size ?: 0,
                    categoryCount = (categoryState.categories as? CategoriesUIState.Success)?.data?.size ?: 0
                )
            }

            item {
                (categoryState.categories as? CategoriesUIState.Success)?.let { catState ->
                    CategorySection(
                        categories = catState.data,
                        authToken = bearerToken, // 🔥 pakai bearer juga
                        articleViewModel = articleViewModel
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Latest Articles", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                    TextButton(onClick = { navController.navigate(ConstHelper.Routes.BLOG) }) {
                        Text("See all", color = Gold, fontSize = 13.sp)
                    }
                }
            }

            when (val state = articleState.articles) {
                is ArticlesUIState.Loading -> item {
                    Box(
                        Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Gold)
                    }
                }

                is ArticlesUIState.Success -> items(state.data.articles.take(5)) { article ->
                    ArticleCard(
                        article = article,
                        authToken = bearerToken, // 🔥 pakai bearer juga
                        onClick = {
                            navController.navigate(ConstHelper.Routes.articleDetail(article.id))
                        }
                    )
                }

                is ArticlesUIState.Error -> item {
                    Box(
                        Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(state.message, color = ErrorRed)
                    }
                }

                else -> {}
            }
        }
    }
}

@Composable
fun HomeHeader(profileState: UIStateProfile, articleCount: Int, categoryCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(GoldDark.copy(0.4f), BlackPrimary)))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Hello,", color = TextSecondary, fontSize = 14.sp)
                    Text(
                        text = (profileState.profile as? ProfileUIState.Success)?.data?.name ?: "Loading...",
                        color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 22.sp
                    )
                }
                Box(
                    modifier = Modifier.size(50.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Gold, GoldDark))),
                    contentAlignment = Alignment.Center
                ) {
                    val initial = (profileState.profile as? ProfileUIState.Success)
                        ?.data?.name?.first()?.uppercase() ?: "?"
                    Text(initial, color = BlackPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Modifier.weight(1f), Icons.Default.Article, articleCount.toString(), "Articles")
                StatCard(Modifier.weight(1f), Icons.Default.Category, categoryCount.toString(), "Categories")
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier, icon: ImageVector, value: String, label: String) {
    Card(
        modifier = modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BlackCard),
        border = BorderStroke(1.dp, GoldDark.copy(0.3f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Gold.copy(0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Gold, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(label, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun CategorySection(categories: List<ResponseCategoryData>, authToken: String, articleViewModel: ArticleViewModel) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text("Categories", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null; articleViewModel.getAllArticles(authToken) },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold, selectedLabelColor = BlackPrimary,
                        containerColor = BlackCard, labelColor = TextSecondary
                    )
                )
            }
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category.id,
                    onClick = { selectedCategory = category.id; articleViewModel.getArticlesByCategory(authToken, category.id) },
                    label = { Text(category.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold, selectedLabelColor = BlackPrimary,
                        containerColor = BlackCard, labelColor = TextSecondary
                    )
                )
            }
        }
    }
}

@Composable
fun ArticleCard(article: ResponseArticleData, authToken: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BlackCard),
        border = BorderStroke(1.dp, BlackSurface)
    ) {
        Column {
            if (article.thumbnail != null) {
                AsyncImage(
                    model = ToolsHelper.getArticleThumbnail(article.id),
                    contentDescription = article.title,
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                        .background(Brush.linearGradient(listOf(GoldDark.copy(0.3f), BlackSurface))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Article, null, tint = Gold.copy(0.5f), modifier = Modifier.size(48.dp))
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(6.dp))
                        .background(if (article.isPublished) SuccessGreen.copy(0.2f) else ErrorRed.copy(0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        if (article.isPublished) "Published" else "Draft",
                        color = if (article.isPublished) SuccessGreen else ErrorRed,
                        fontSize = 11.sp, fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(article.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(article.content, color = TextSecondary, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(article.createdAt.take(10), color = TextHint, fontSize = 11.sp)
                    Icon(Icons.Default.ArrowForward, null, tint = Gold, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}