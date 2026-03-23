package org.delcom.blog.ui.screens.category

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryFormScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    categoryViewModel: CategoryViewModel,
    categoryId: String? = null
) {
    val isEdit = categoryId != null
    val authState by authViewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val authToken = remember(authState.auth) {
        (authState.auth as? AuthUIState.Success)?.data?.authToken ?: ""
    }

    LaunchedEffect(authToken) {
        if (authToken.isNotEmpty() && isEdit) {
            // Pre-fill dari list yang sudah ada
        }
    }

    LaunchedEffect(categoryState.categories, categoryId) {
        if (isEdit) {
            (categoryState.categories as? CategoriesUIState.Success)?.data?.find { it.id == categoryId }?.let {
                name = it.name
                description = it.description ?: ""
            }
        }
    }

    LaunchedEffect(categoryState.categoryAdd, categoryState.categoryChange) {
        val addState = categoryState.categoryAdd
        val changeState = categoryState.categoryChange
        if (addState is CategoryActionUIState.Success) {
            snackbarHost.showSnackbar(addState.message)
            categoryViewModel.resetActions()
            navController.popBackStack()
        }
        if (changeState is CategoryActionUIState.Success) {
            snackbarHost.showSnackbar(changeState.message)
            categoryViewModel.resetActions()
            navController.popBackStack()
        }
    }

    Scaffold(
        containerColor = BlackPrimary,
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Category" else "New Category", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
            Spacer(Modifier.height(8.dp))

            Text("Category Name", color = TextSecondary, fontSize = 13.sp)
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter category name", color = TextHint) },
                leadingIcon = { Icon(Icons.Default.Category, null, tint = Gold) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                ),
                singleLine = true
            )

            Text("Description (optional)", color = TextSecondary, fontSize = 13.sp)
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                placeholder = { Text("Enter description", color = TextHint) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                ),
                maxLines = 5
            )

            Spacer(Modifier.height(8.dp))

            val isLoading = categoryState.categoryAdd is CategoryActionUIState.Loading ||
                    categoryState.categoryChange is CategoryActionUIState.Loading

            Button(
                onClick = {
                    val desc = description.ifBlank { null }
                    if (isEdit) categoryViewModel.putCategory(authToken, categoryId!!, name, desc)
                    else categoryViewModel.postCategory(authToken, name, desc)
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                enabled = !isLoading && name.isNotBlank()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(Brush.linearGradient(listOf(Gold, GoldDark)), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = BlackPrimary, modifier = Modifier.size(22.dp))
                    } else {
                        Text(
                            if (isEdit) "Update Category" else "Create Category",
                            fontWeight = FontWeight.Bold, color = BlackPrimary, fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}