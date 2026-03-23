package org.delcom.blog.ui.screens.blog

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.helper.ToolsHelper
import org.delcom.blog.network.ResponseCommentData
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlogDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    articleViewModel: ArticleViewModel,
    commentViewModel: CommentViewModel,
    articleId: String
) {
    val authState by authViewModel.uiState.collectAsState()
    val articleState by articleViewModel.uiState.collectAsState()
    val commentState by commentViewModel.uiState.collectAsState()
    var commentInput by remember { mutableStateOf("") }

    val authToken = remember(authState.auth) {
        (authState.auth as? AuthUIState.Success)?.data?.authToken ?: ""
    }

    LaunchedEffect(articleId) {
        if (authToken.isNotEmpty()) {
            articleViewModel.getArticleById(authToken, articleId)
            commentViewModel.getCommentsByArticle(authToken, articleId)
        }
    }

    LaunchedEffect(commentState.commentAdd) {
        if (commentState.commentAdd is CommentActionUIState.Success) {
            commentInput = ""
            commentViewModel.getCommentsByArticle(authToken, articleId)
        }
    }

    Scaffold(
        containerColor = BlackPrimary,
        topBar = {
            TopAppBar(
                title = { Text("Article Detail", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(ConstHelper.Routes.articleEdit(articleId)) }) {
                        Icon(Icons.Default.Edit, null, tint = Gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackSecondary)
            )
        },
        bottomBar = {
            // Comment Input Bar
            Surface(color = BlackSecondary, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = commentInput, onValueChange = { commentInput = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Write a comment...", color = TextHint) },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                        ),
                        maxLines = 3
                    )
                    IconButton(
                        onClick = {
                            if (commentInput.isNotBlank()) {
                                commentViewModel.postComment(authToken, commentInput, articleId)
                            }
                        },
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Gold, GoldDark)))
                    ) {
                        Icon(Icons.Default.Send, null, tint = BlackPrimary)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            when (val state = articleState.article) {
                is ArticleUIState.Loading -> Box(Modifier.fillMaxWidth().padding(80.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Gold)
                }
                is ArticleUIState.Success -> {
                    val article = state.data
                    // Thumbnail
                    if (article.thumbnail != null) {
                        AsyncImage(
                            model = ToolsHelper.getArticleThumbnail(article.id),
                            contentDescription = article.title,
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        // Status badge
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .background(if (article.isPublished) SuccessGreen.copy(0.2f) else ErrorRed.copy(0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                if (article.isPublished) "Published" else "Draft",
                                color = if (article.isPublished) SuccessGreen else ErrorRed,
                                fontSize = 12.sp, fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(article.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(article.createdAt.take(10), color = TextHint, fontSize = 12.sp)
                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(color = BlackSurface)
                        Spacer(Modifier.height(16.dp))
                        Text(article.content, color = TextSecondary, fontSize = 15.sp, lineHeight = 24.sp)
                    }

                    // Comments Section
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text("Comments", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(12.dp))

                        when (val cs = commentState.comments) {
                            is CommentsUIState.Loading -> CircularProgressIndicator(color = Gold, modifier = Modifier.size(24.dp))
                            is CommentsUIState.Success -> {
                                if (cs.data.isEmpty()) {
                                    Text("No comments yet. Be the first!", color = TextHint, fontSize = 13.sp)
                                } else {
                                    cs.data.forEach { comment ->
                                        CommentItem(comment = comment, onDelete = {
                                            commentViewModel.deleteComment(authToken, comment.id)
                                        })
                                        Spacer(Modifier.height(8.dp))
                                    }
                                }
                            }
                            is CommentsUIState.Error -> Text(cs.message, color = ErrorRed, fontSize = 13.sp)
                            else -> {}
                        }
                        Spacer(Modifier.height(80.dp))
                    }
                }
                is ArticleUIState.Error -> Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text(state.message, color = ErrorRed)
                }
                else -> {}
            }
        }
    }
}

@Composable
fun CommentItem(comment: ResponseCommentData, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BlackCard),
        border = BorderStroke(1.dp, BlackSurface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Gold.copy(0.5f), GoldDark.copy(0.5f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = BlackPrimary, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(comment.content, color = TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(comment.createdAt.take(10), color = TextHint, fontSize = 11.sp)
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Delete, null, tint = ErrorRed, modifier = Modifier.size(16.dp))
            }
        }
    }
}