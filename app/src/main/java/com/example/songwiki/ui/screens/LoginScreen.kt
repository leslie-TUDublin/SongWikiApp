package com.example.songwiki.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.songwiki.R
import com.example.songwiki.ui.viewmodel.SongViewModel

@Composable
fun LoginScreen(
    songViewModel: SongViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    // ============================================================================
    // UI STATE (Input fields & Loading spinner state from ViewModel)
    // ============================================================================
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    val isLoading by songViewModel.isLoading.collectAsState()

    // ============================================================================
    // SMART HACKER PROTECTION (Input Validation)
    // ============================================================================
    // Ensures username contains at least one letter, one number, and is 4+ characters long
    fun isValidUsername(user: String): Boolean {
        val regex = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{4,}$".toRegex()
        return regex.matches(user)
    }

    // ============================================================================
    // SCREEN LAYOUT
    // ============================================================================
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Localized Screen Title ("Welcome to SongWiki")
        Text(
            text = stringResource(R.string.login_title),
            fontSize = 32.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 1. Username Input Field
        OutlinedTextField(
            value = username,
            onValueChange = { username = it; errorText = "" },
            label = { Text(stringResource(R.string.username_label)) },
            modifier = Modifier.fillMaxWidth(),
            isError = errorText.isNotEmpty() && !isValidUsername(username)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Password Input Field (Hidden characters)
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorText = "" },
            label = { Text(stringResource(R.string.password_label)) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            isError = errorText.isNotEmpty() && password.length < 4
        )

        // Display validation or authentication error message
        if (errorText.isNotEmpty()) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ============================================================================
        // LOGIN BUTTON WITH DATABASE CHECK
        // ============================================================================
        Button(
            onClick = {
                if (!isValidUsername(username)) {
                    errorText = "Invalid Username format (e.g., admin1)."
                } else if (password.length < 4) {
                    errorText = "Password must be at least 4 characters."
                } else {
                    // Call the Room Database via ViewModel to verify credentials
                    songViewModel.loginUser(username, password) { isSuccess ->
                        if (isSuccess) {
                            onLoginSuccess() // Navigate to HomeScreen
                        } else {
                            errorText = "Invalid password or user not found."
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(stringResource(R.string.login_button), fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation link to the Registration screen
        TextButton(onClick = onNavigateToRegister) {
            Text(stringResource(R.string.no_account_register))
        }
    }
}