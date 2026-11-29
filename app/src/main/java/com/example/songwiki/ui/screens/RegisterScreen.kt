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
fun RegisterScreen(
    songViewModel: SongViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    // ============================================================================
    // UI STATE (Input fields & Loading spinner state from ViewModel)
    // ============================================================================
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    val isLoading by songViewModel.isLoading.collectAsState()

    // ============================================================================
    // FOOLPROOFING FUNCTION (Input Validation)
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
        // Localized Screen Title ("Create an Account")
        Text(
            text = stringResource(R.string.create_account_title),
            fontSize = 32.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 1. Username Input Field
        OutlinedTextField(
            value = username,
            onValueChange = { username = it; errorText = "" },
            label = { Text(stringResource(R.string.username_label)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Password Input Field (Hidden characters)
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorText = "" },
            label = { Text(stringResource(R.string.password_label)) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Confirm Password Input Field (Hidden characters)
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; errorText = "" },
            label = { Text(stringResource(R.string.confirm_password_label)) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        // Display validation or database registration error message
        if (errorText.isNotEmpty()) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ============================================================================
        // REGISTER BUTTON WITH DATABASE INSERTION
        // ============================================================================
        Button(
            onClick = {
                if (!isValidUsername(username)) {
                    errorText = "Username must contain letters and numbers (e.g., user7)."
                } else if (password.length < 4) {
                    errorText = "Password must be at least 4 characters."
                } else if (password != confirmPassword) {
                    errorText = "Passwords do not match."
                } else {
                    // Call ViewModel to save the new user in the Room Database
                    songViewModel.registerUser(username, password) { isSuccess, message ->
                        if (isSuccess) {
                            onRegisterSuccess() // Go back to login screen
                        } else {
                            errorText = message ?: "Registration failed."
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
                Text(stringResource(R.string.register_button), fontSize = 18.sp)
            }
        }

        // Navigation link back to Login screen
        TextButton(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.already_have_account))
        }
    }
}
