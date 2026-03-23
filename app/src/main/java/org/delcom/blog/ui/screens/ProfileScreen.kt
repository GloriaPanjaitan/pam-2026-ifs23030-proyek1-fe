package org.delcom.blog.ui.screens.profile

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.ui.components.BottomNavBar
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel
) {
    val authState by authViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()
    var showEditForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val authToken = remember(authState.auth) {
        (authState.auth as? AuthUIState.Success)?.data?.authToken ?: ""
    }

    LaunchedEffect(authToken) {
        if (authToken.isNotEmpty()) profileViewModel.getProfile(authToken)
    }

    // Pre-fill form when profile loaded
    LaunchedEffect(profileState.profile) {
        (profileState.profile as? ProfileUIState.Success)?.let { s ->
            name = s.data.name
            username = s.data.username
        }
    }

    LaunchedEffect(profileState.profileAction) {
        when (val action = profileState.profileAction) {
            is ProfileActionUIState.Success -> {
                snackbarHost.showSnackbar(action.message)
                profileViewModel.getProfile(authToken)
                showEditForm = false
            }
            is ProfileActionUIState.Error -> snackbarHost.showSnackbar(action.message)
            else -> {}
        }
    }

    LaunchedEffect(authState.logout) {
        if (authState.logout is AuthActionUIState.Success) {
            navController.navigate(ConstHelper.Routes.AUTH_LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = BlackCard,
            title = { Text("Logout", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { authViewModel.logout(authToken) }) {
                    Text("Logout", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    Scaffold(
        containerColor = BlackPrimary,
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = TextPrimary, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.Default.Logout, null, tint = ErrorRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackSecondary)
            )
        },
        bottomBar = {
            BottomNavBar(currentRoute = ConstHelper.Routes.PROFILE, navController = navController)
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Avatar
            Box(
                modifier = Modifier.size(90.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Gold, GoldDark))),
                contentAlignment = Alignment.Center
            ) {
                val initial = (profileState.profile as? ProfileUIState.Success)
                    ?.data?.name?.first()?.uppercase() ?: "A"
                Text(initial, color = BlackPrimary, fontWeight = FontWeight.Bold, fontSize = 36.sp)
            }

            Spacer(Modifier.height(16.dp))

            when (val ps = profileState.profile) {
                is ProfileUIState.Loading -> CircularProgressIndicator(color = Gold)
                is ProfileUIState.Success -> {
                    Text(ps.data.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text("@${ps.data.username}", color = TextSecondary, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(ps.data.createdAt.take(10), color = TextHint, fontSize = 12.sp)
                }
                else -> {}
            }

            Spacer(Modifier.height(24.dp))

            // Category shortcut button
            OutlinedButton(
                onClick = { navController.navigate(ConstHelper.Routes.CATEGORY) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldDark.copy(0.5f))
            ) {
                Icon(Icons.Default.Category, null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Manage Categories", color = Gold)
            }

            Spacer(Modifier.height(12.dp))

            // Edit toggle button
            OutlinedButton(
                onClick = { showEditForm = !showEditForm },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldDark.copy(0.5f))
            ) {
                Icon(if (showEditForm) Icons.Default.ExpandLess else Icons.Default.Edit, null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (showEditForm) "Cancel Edit" else "Edit Profile", color = Gold)
            }

            if (showEditForm) {
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BlackCard)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        listOf(
                            Triple("Full Name", name, { v: String -> name = v }),
                            Triple("Username", username, { v: String -> username = v }),
                            Triple("Current Password", password, { v: String -> password = v }),
                            Triple("New Password (optional)", newPassword, { v: String -> newPassword = v })
                        ).forEachIndexed { i, (label, value, onChange) ->
                            if (i > 0) Spacer(Modifier.height(14.dp))
                            Text(label, color = TextSecondary, fontSize = 13.sp)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = value, onValueChange = onChange,
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (i >= 2) PasswordVisualTransformation() else VisualTransformation.None,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                                ),
                                singleLine = true
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = { profileViewModel.updateProfile(authToken, name, username, password, newPassword) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            enabled = profileState.profileAction !is ProfileActionUIState.Loading
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .background(Brush.linearGradient(listOf(Gold, GoldDark)), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profileState.profileAction is ProfileActionUIState.Loading) {
                                    CircularProgressIndicator(color = BlackPrimary, modifier = Modifier.size(22.dp))
                                } else {
                                    Text("Save Changes", fontWeight = FontWeight.Bold, color = BlackPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}