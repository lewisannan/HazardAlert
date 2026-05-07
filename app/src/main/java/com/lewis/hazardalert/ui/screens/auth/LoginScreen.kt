package com.lewis.hazardalert.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.lewis.hazardalert.ui.navigation.ROUT_REGISTER
import com.lewis.hazardalert.ui.navigation.ROUT_SCAFFOLD
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import com.lewis.hazardalert.utils.PreferencesManager

private val BgDark  = Color(0xFF0A0A0A)
private val BgMid   = Color(0xFF1C1C1C)
private val AccentR = Color(0xFFF30707)
private val FieldBg = Color(0xFF2A2A2A)

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = PreferencesManager(context)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPw by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()

    // Already logged in → skip to home
    LaunchedEffect(Unit) {
        if (auth.currentUser != null) {
            navController.navigate(ROUT_SCAFFOLD) { popUpTo(0) { inclusive = true } }
        }
    }

    LoginContent(
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        showPw = showPw,
        onToggleShowPw = { showPw = !showPw },
        loading = loading,
        errorMsg = errorMsg,
        onSignInClick = {
            if (email.isBlank() || password.isBlank()) {
                errorMsg = "Please fill in all fields"
                return@LoginContent
            }
            loading = true
            errorMsg = ""
            auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener {
                    prefs.userName = it.user?.displayName ?: email.substringBefore("@")
                    loading = false
                    navController.navigate(ROUT_SCAFFOLD) { popUpTo(0) { inclusive = true } }
                }
                .addOnFailureListener {
                    loading = false
                    errorMsg = it.message ?: "Login failed"
                }
        },
        onRegisterClick = { navController.navigate(ROUT_REGISTER) }
    )
}

@Composable
fun LoginContent(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPw: Boolean,
    onToggleShowPw: () -> Unit,
    loading: Boolean,
    errorMsg: String,
    onSignInClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDark, BgMid))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🚨", fontSize = 52.sp)
            Spacer(Modifier.height(12.dp))
            Text("Welcome Back", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Sign in to HazardAlert", fontSize = 14.sp, color = Color(0x80FFFFFF))

            Spacer(Modifier.height(36.dp))

            // Email field
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, null, tint = AccentR) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentR,
                    unfocusedBorderColor = Color(0x44FFFFFF),
                    focusedLabelColor = AccentR,
                    unfocusedLabelColor = Color(0x80FFFFFF),
                    cursorColor = AccentR,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(14.dp))

            // Password field
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = AccentR) },
                trailingIcon = {
                    IconButton(onClick = onToggleShowPw) {
                        Icon(
                            if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            null, tint = Color(0x80FFFFFF)
                        )
                    }
                },
                visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentR,
                    unfocusedBorderColor = Color(0x44FFFFFF),
                    focusedLabelColor = AccentR,
                    unfocusedLabelColor = Color(0x80FFFFFF),
                    cursorColor = AccentR,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            if (errorMsg.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg, color = AccentR, fontSize = 13.sp, textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onSignInClick,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentR)
            ) {
                if (loading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Sign In", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(20.dp))

            Row {
                Text("Don't have an account? ", color = Color(0x80FFFFFF), fontSize = 14.sp)
                Text(
                    "Register",
                    color = AccentR,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onRegisterClick() }
                )
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    HazardAlertTheme {
        LoginContent(
            email = "",
            onEmailChange = {},
            password = "",
            onPasswordChange = {},
            showPw = false,
            onToggleShowPw = {},
            loading = false,
            errorMsg = "",
            onSignInClick = {},
            onRegisterClick = {}
        )
    }
}
