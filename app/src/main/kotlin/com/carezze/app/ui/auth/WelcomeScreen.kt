package com.fpculcasi.carezze.ui.auth

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.content.res.Configuration.UI_MODE_TYPE_NORMAL
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpculcasi.carezze.BuildConfig
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.ui.components.PillButton
import com.fpculcasi.carezze.ui.theme.BrandTheme
import com.fpculcasi.carezze.ui.theme.BrandShapes
import com.fpculcasi.carezze.ui.theme.CarezzeTheme
import com.fpculcasi.carezze.ui.theme.rememberBrandGradient

@Composable
fun WelcomeScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.Anonymous, is AuthUiState.Authenticated -> onNavigateToDashboard()
            else -> Unit
        }
    }

    WelcomeContent(
        isLoading = authState is AuthUiState.Loading,
        onContinueLocally = viewModel::continueLocally,
        onNavigateToLogin = onNavigateToLogin,
        onGoogleSignIn = viewModel::signInOrLinkWithGoogle,
    )
}

@Composable
internal fun WelcomeContent(
    isLoading: Boolean,
    onContinueLocally: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onGoogleSignIn: (String) -> Unit,
) {
    Scaffold { padding ->
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                        .background(rememberBrandGradient())
                        .padding(top = padding.calculateTopPadding())
                        .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier.size(132.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.carezzelogo),
                        contentDescription = "logo",
                        modifier = Modifier.size(104.dp),
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Carezze",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandTheme.colors.onSurface,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Monitora i bisogni delle persone a te più care",
                    style = MaterialTheme.typography.bodyLarge,
                    color = BrandTheme.colors.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 24.dp, bottom = padding.calculateBottomPadding()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PillButton(
                    text = "Continua in locale",
                    onClick = onContinueLocally,
                    enabled = !isLoading,
                )

                OutlinedButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = BrandShapes.Pill,
                ) {
                    Text("Accedi / Registrati", fontWeight = FontWeight.Bold)
                }

                GoogleSignInButton(
                    onIdTokenReceived = onGoogleSignIn,
                    onError = {},
                )

                Text(
                    "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Composable
private fun WelcomeContentPreview() {
    CarezzeTheme {
        WelcomeContent(
            isLoading = false,
            onContinueLocally = {},
            onNavigateToLogin = {},
            onGoogleSignIn = {},
        )
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Composable
private fun WelcomeContentLoadingPreview() {
    CarezzeTheme {
        WelcomeContent(
            isLoading = true,
            onContinueLocally = {},
            onNavigateToLogin = {},
            onGoogleSignIn = {},
        )
    }
}
