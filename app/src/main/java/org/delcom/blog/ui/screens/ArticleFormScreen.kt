package org.delcom.blog.ui.screens.article

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.helper.ToolsHelper
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleFormScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    articleViewModel: ArticleViewModel,
    categoryViewModel: CategoryViewModel,
    articleId: String? = null
) {
    val context = LocalContext.current
    val isEdit = articleId != null
    val authState by authViewModel.uiState.collectAsState()
    val articleState by articleViewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isPublished by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf("") }
    var selectedCategoryName by remember { mutableStateOf("Select Category") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var thumbnailUri by remember { mutableStateOf<Uri?>(null) }

    val authToken = remember(authState.auth) {
        (authState.auth as? AuthUIState.Success)?.data?.authToken ?: ""
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        thumbnailUri = uri
    }

    LaunchedEffect(authToken) {
        if (authToken.isNotEmpty()) {
            categoryViewModel.getAllCategories(authToken)
            if (isEdit) articleViewModel.getArticleById(authToken, articleId!!)
        }
    }

    // Pre-fill saat edit
    LaunchedEffect(articleState.article) {
        if (isEdit) {
            (articleState.article as? ArticleUIState.Success)?.let { s ->
                title = s.data.title
                content = s.data.content
                isPublished = s.data.isPublished
                selectedCategoryId = s.data.categoryId
            }
        }
    }

    // Pre-fill nama kategori
    LaunchedEffect(categoryState.categories, selectedCategoryId) {
        if (selectedCategoryId.isNotEmpty()) {
            (categoryState.categories as? CategoriesUIState.Success)?.data?.find {
                it.id == selectedCategoryId
            }?.let { selectedCategoryName = it.name }
        }
    }

    // Handle success
    LaunchedEffect(articleState.articleAdd, articleState.articleChange) {
        val addState = articleState.articleAdd
        val changeState = articleState.articleChange
        if (addState is ArticleActionUIState.Success) {
            snackbarHost.showSnackbar(addState.message)
            articleViewModel.resetActions()
            navController.popBackStack()
        }
        if (changeState is ArticleActionUIState.Success) {
            snackbarHost.showSnackbar(changeState.message)
            articleViewModel.resetActions()
            navController.popBackStack()
        }
    }

    Scaffold(
        containerColor = BlackPrimary,
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Article" else "New Article", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackSecondary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Thumbnail picker
            Box(
                modifier = Modifier
                    .fillMaxWidth().height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlackCard)
                    .border(BorderStroke(1.dp, BlackSurface), RoundedCornerShape(16.dp))
                    .clickable { imagePicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (thumbnailUri != null) {
                    AsyncImage(
                        model = thumbnailUri, contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else if (isEdit && (articleState.article as? ArticleUIState.Success)?.data?.thumbnail != null) {
                    AsyncImage(
                        model = ToolsHelper.getArticleThumbnail(articleId!!),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Image, null, tint = TextHint, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Tap to select thumbnail", color = TextHint, fontSize = 13.sp)
                    }
                }
            }

            // Title
            Text("Title", color = TextSecondary, fontSize = 13.sp)
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Article title", color = TextHint) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                ),
                singleLine = true
            )

            // Category dropdown
            Text("Category", color = TextSecondary, fontSize = 13.sp)
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedCategoryName,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                    )
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier.background(BlackCard)
                ) {
                    (categoryState.categories as? CategoriesUIState.Success)?.data?.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name, color = TextPrimary) },
                            onClick = {
                                selectedCategoryId = cat.id
                                selectedCategoryName = cat.name
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Content
            Text("Content", color = TextSecondary, fontSize = 13.sp)
            OutlinedTextField(
                value = content, onValueChange = { content = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp),
                placeholder = { Text("Write your article content...", color = TextHint) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                ),
                maxLines = 15
            )

            // Published toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Publish Article", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(if (isPublished) "Visible to public" else "Saved as draft", color = TextHint, fontSize = 12.sp)
                }
                Switch(
                    checked = isPublished, onCheckedChange = { isPublished = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = BlackPrimary, checkedTrackColor = Gold, uncheckedTrackColor = BlackSurface)
                )
            }

            Spacer(Modifier.height(8.dp))

            val isLoading = articleState.articleAdd is ArticleActionUIState.Loading ||
                    articleState.articleChange is ArticleActionUIState.Loading

            Button(
                onClick = {
                    if (isEdit) {
                        articleViewModel.putArticle(authToken, articleId!!, title, content, selectedCategoryId, isPublished)
                        thumbnailUri?.let { uri ->
                            val part = ToolsHelper.uriToMultipart(context, uri, "file")
                            articleViewModel.putArticleThumbnail(authToken, articleId, part)
                        }
                    } else {
                        articleViewModel.postArticle(authToken, title, content, selectedCategoryId, isPublished)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                enabled = !isLoading && title.isNotBlank() && content.isNotBlank() && selectedCategoryId.isNotEmpty()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(Brush.linearGradient(listOf(Gold, GoldDark)), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = BlackPrimary, modifier = Modifier.size(24.dp))
                    } else {
                        Text(if (isEdit) "Update Article" else "Create Article", fontWeight = FontWeight.Bold, color = BlackPrimary, fontSize = 16.sp)
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}