package com.lewis.hazardalert.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.google.firebase.auth.UserProfileChangeRequest
import com.lewis.hazardalert.ui.navigation.ROUT_SCAFFOLD
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import com.lewis.hazardalert.utils.PreferencesManager

private val BgDark  = Color(0xFF0A0A0A)
private val BgMid   = Color(0xFF1C1C1C)
private val AccentR = Color(0xFFF30707)

@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = PreferencesManager(context)
    val auth = FirebaseAuth.getInstance()

    var name     by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }
    var showPw   by remember { mutableStateOf(false) }
    var loading  by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    RegisterContent(
        name = name,
        onNameChange = { name = it },
        phone = phone,
        onPhoneChange = { phone = it },
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        confirm = confirm,
        onConfirmChange = { confirm = it },
        showPw = showPw,
        onToggleShowPw = { showPw = !showPw },
        loading = loading,
        errorMsg = errorMsg,
        onCreateAccountClick = {
            when {
                name.isBlank() || phone.isBlank() || email.isBlank() || password.isBlank() ->
                    errorMsg = "Please fill in all fields"
                password != confirm ->
                    errorMsg = "Passwords do not match"
                password.length < 6 ->
                    errorMsg = "Password must be at least 6 characters"
                else -> {
                    loading = true
                    errorMsg = ""
                    auth.createUserWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener { result ->
                            result.user?.updateProfile(
                                UserProfileChangeRequest.Builder()
                                    .setDisplayName(name).build()
                            )
                            prefs.userName = name
                            prefs.userPhone = phone
                            loading = false
                            navController.navigate(ROUT_SCAFFOLD) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                        .addOnFailureListener {
                            loading = false
                            errorMsg = it.message ?: "Registration failed"
                        }
                }
            }
        },
        onSignInClick = { navController.popBackStack() }
    )
}

@Composable
fun RegisterContent(
    name: String,
    onNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirm: String,
    onConfirmChange: (String) -> Unit,
    showPw: Boolean,
    onToggleShowPw: () -> Unit,
    loading: Boolean,
    errorMsg: String,
    onCreateAccountClick: () -> Unit,
    onSignInClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDark, BgMid)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Create Account", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Join HazardAlert for free", fontSize = 14.sp, color = Color(0x80FFFFFF))

            Spacer(Modifier.height(32.dp))

            listOf(
                Triple("Full Name", Icons.Default.Person, name) to onNameChange,
                Triple("Phone Number", Icons.Default.Phone, phone) to onPhoneChange,
                Triple("Email", Icons.Default.Email, email) to onEmailChange
            ).forEach { (triple, setter) ->
                val (label, icon, value) = triple
                OutlinedTextField(
                    value = value,
                    onValueChange = setter,
                    label = { Text(label) },
                    leadingIcon = { Icon(icon, null, tint = AccentR) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = when (label) {
                            "Phone Number" -> KeyboardType.Phone
                            "Email" -> KeyboardType.Email
                            else -> KeyboardType.Text
                        }
                    ),
                    colors = authFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(12.dp))
            }

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = AccentR) },
                trailingIcon = {
                    IconButton(onClick = onToggleShowPw) {
                        Icon(if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            null, tint = Color(0x80FFFFFF))
                    }
                },
                visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = authFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(12.dp))

            // Confirm password
            OutlinedTextField(
                value = confirm,
                onValueChange = onConfirmChange,
                label = { Text("Confirm Password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = AccentR) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = authFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )

            if (errorMsg.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(errorMsg, color = AccentR, fontSize = 13.sp, textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onCreateAccountClick,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentR)
            ) {
                if (loading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Create Account", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(20.dp))

            Row {
                Text("Already have an account? ", color = Color(0x80FFFFFF), fontSize = 14.sp)
                Text(
                    "Sign In",
                    color = AccentR,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onSignInClick() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    HazardAlertTheme {
        RegisterContent(
            name = "",
            onNameChange = {},
            phone = "",
            onPhoneChange = {},
            email = "",
            onEmailChange = {},
            password = "",
            onPasswordChange = {},
            confirm = "",
            onConfirmChange = {},
            showPw = false,
            onToggleShowPw = {},
            loading = false,
            errorMsg = "",
            onCreateAccountClick = {},
            onSignInClick = {}
        )
    }
}

@Composable
fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = Color(0xFFF30707),
    unfocusedBorderColor = Color(0x44FFFFFF),
    focusedLabelColor    = Color(0xFFF30707),
    unfocusedLabelColor  = Color(0x80FFFFFF),
    cursorColor          = Color(0xFFF30707),
    focusedTextColor     = Color.White,
    unfocusedTextColor   = Color.White
)
