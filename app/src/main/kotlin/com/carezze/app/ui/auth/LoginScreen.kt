package com.fpculcasi.carezze.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.ui.theme.CarezzeTheme

@Composable
fun LoginScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val passwordVisible by viewModel.passwordVisible.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.Anonymous, is AuthUiState.Authenticated -> onNavigateToDashboard()
            else -> Unit
        }
    }

    LoginContent(
        errorMessage = errorMessage,
        passwordVisible = passwordVisible,
        onTogglePasswordVisible = viewModel::togglePasswordVisible,
        onLogin = viewModel::signIn,
        onClearError = viewModel::clearError,
        onNavigateToRegister = onNavigateToRegister,
        onNavigateToForgotPassword = onNavigateToForgotPassword,
        onNavigateBack = onNavigateBack,
        onGoogleSignIn = viewModel::signInOrLinkWithGoogle,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoginContent(
    errorMessage: String?,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onClearError: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateBack: () -> Unit,
    onGoogleSignIn: (String) -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accedi") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(painterResource(R.drawable.baseline_arrow_back_24), contentDescription = "Indietro")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    onClearError()
                },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    onClearError()
                },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation =
                    if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                trailingIcon = {
                    val icon = if (passwordVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off
                    val description = if (passwordVisible) "Hide password" else "Show password"

                    IconButton(onClick = { onTogglePasswordVisible() }) {
                        Icon(painter = painterResource(icon), contentDescription = description)
                    }
                },
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onLogin(email.trim(), password) },
                modifier = Modifier.fillMaxWidth(),
                enabled = email.isNotBlank() && password.isNotBlank(),
            ) {
                Text("Accedi")
            }

            TextButton(onClick = onNavigateToForgotPassword) {
                Text("Password dimenticata?")
            }

            TextButton(onClick = onNavigateToRegister) {
                Text("Non hai un account? Registrati")
            }

            GoogleSignInButton(
                onIdTokenReceived = onGoogleSignIn,
                onError = { onClearError() },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LoginContentPreview() {
    CarezzeTheme {
        LoginContent(
            errorMessage = null,
            passwordVisible = false,
            onTogglePasswordVisible = {},
            onLogin = { _, _ -> },
            onClearError = {},
            onNavigateToRegister = {},
            onNavigateToForgotPassword = {},
            onNavigateBack = {},
            onGoogleSignIn = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LoginContentErrorPreview() {
    CarezzeTheme {
        LoginContent(
            errorMessage = "Email o password errati",
            passwordVisible = false,
            onTogglePasswordVisible = {},
            onLogin = { _, _ -> },
            onClearError = {},
            onNavigateToRegister = {},
            onNavigateToForgotPassword = {},
            onNavigateBack = {},
            onGoogleSignIn = {},
        )
    }
}
