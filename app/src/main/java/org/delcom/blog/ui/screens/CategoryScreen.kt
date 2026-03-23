package org.delcom.blog.ui.screens.category

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.network.ResponseCategoryData
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    categoryViewModel: CategoryViewModel
) {
    val authState by authViewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()
    var deleteTargetId by remember { mutableStateOf<String?>(null) }

    val authToken = remember(authState.auth) {
        (authState.auth as? AuthUIState.Success)?.data?.authToken ?: ""
    }

    LaunchedEffect(authToken) {
        if (authToken.isNotEmpty()) categoryViewModel.getAllCategories(authToken)
    }

    LaunchedEffect(categoryState.categoryDelete) {
        if (categoryState.categoryDelete is CategoryActionUIState.Success) {
            snackbarHost.showSnackbar("Category deleted")
            categoryViewModel.getAllCategories(authToken)
            categoryViewModel.resetActions()
        }
    }

    if (deleteTargetId != null) {
        AlertDialog(
            onDismissRequest = { deleteTargetId = null },
            containerColor = BlackCard,
            title = { Text("Delete Category", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this category?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    categoryViewModel.deleteCategory(authToken, deleteTargetId!!)
                    deleteTargetId = null
                }) {
                    Text("Delete", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetId = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    Scaffold(
        containerColor = BlackPrimary,
        topBar = {
            TopAppBar(
                title = { Text("Categories", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackSecondary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(ConstHelper.Routes.CATEGORY_ADD) },
                containerColor = Gold, contentColor = BlackPrimary, shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Add Category")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (val state = categoryState.categories) {
                is CategoriesUIState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Gold)
                    }
                }
                is CategoriesUIState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(80.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Category, null, tint = TextHint, modifier = Modifier.size(64.dp))
                                    Spacer(Modifier.height(12.dp))
                                    Text("No categories yet", color = TextHint, fontSize = 16.sp)
                                }
                            }
                        }
                    } else {
                        items(state.data) { category ->
                            CategoryItem(
                                category = category,
                                onEdit = { navController.navigate(ConstHelper.Routes.categoryEdit(category.id)) },
                                onDelete = { deleteTargetId = category.id }
                            )
                        }
                    }
                }
                is CategoriesUIState.Error -> item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text(state.message, color = ErrorRed)
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun CategoryItem(category: ResponseCategoryData, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BlackCard),
        border = BorderStroke(1.dp, BlackSurface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(Gold.copy(0.2f), GoldDark.copy(0.2f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Category, null, tint = Gold, modifier = Modifier.size(22.dp))
                }
                Column {
                    Text(category.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    if (!category.description.isNullOrBlank()) {
                        Text(category.description, color = TextSecondary, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, null, tint = Gold, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}