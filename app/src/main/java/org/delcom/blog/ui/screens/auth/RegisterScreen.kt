package org.delcom.blog.ui.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import org.delcom.blog.ui.theme.*
import org.delcom.blog.ui.viewmodels.*

@Composable
fun RegisterScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel
) {
    val uiState by authViewModel.uiState.collectAsState()
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.register) {
        when (val reg = uiState.register) {
            is AuthActionUIState.Success -> {
                snackbarHost.showSnackbar("Register berhasil! Silakan login.")
                navController.popBackStack()
            }
            is AuthActionUIState.Error -> snackbarHost.showSnackbar(reg.message)
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GoldDark.copy(0.2f), BlackPrimary)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(60.dp))

            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Gold, GoldDark))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PersonAdd, null, tint = BlackPrimary, modifier = Modifier.size(48.dp))
            }

            Spacer(Modifier.height(24.dp))
            Text("Create Account", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Join the blog platform", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.height(48.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BlackCard),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {

                    // Name
                    Text("Full Name", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Enter full name", color = TextHint) },
                        leadingIcon = { Icon(Icons.Default.Badge, null, tint = Gold) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                        ),
                        singleLine = true
                    )

                    Spacer(Modifier.height(14.dp))

                    // Username
                    Text("Username", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = username, onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Enter username", color = TextHint) },
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = Gold) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                        ),
                        singleLine = true
                    )

                    Spacer(Modifier.height(14.dp))

                    // Password
                    Text("Password", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Enter password", color = TextHint) },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Gold) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null, tint = TextSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold, unfocusedBorderColor = BlackSurface,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Gold
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )

                    Spacer(Modifier.height(28.dp))

                    Button(
                        onClick = { authViewModel.register(name, username, password) },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        enabled = uiState.register !is AuthActionUIState.Loading
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(Gold, GoldDark)), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.register is AuthActionUIState.Loading) {
                                CircularProgressIndicator(color = BlackPrimary, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Register", fontWeight = FontWeight.Bold, color = BlackPrimary, fontSize = 16.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    TextButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Already have an account? ", color = TextSecondary, fontSize = 13.sp)
                        Text("Sign In", color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}