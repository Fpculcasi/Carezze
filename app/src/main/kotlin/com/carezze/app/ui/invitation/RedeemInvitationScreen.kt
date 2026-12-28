package com.fpculcasi.carezze.ui.invitation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpculcasi.carezze.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedeemInvitationScreen(
    onNavigateBack: () -> Unit,
    viewModel: RedeemInvitationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var code by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riscatta Invito") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(painterResource(R.drawable.baseline_arrow_back_24), contentDescription = "Indietro")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            when (val state = uiState) {
                is RedeemInvitationUiState.Idle, is RedeemInvitationUiState.Error -> {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Inserisci il codice invito",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Il codice è composto da 8 caratteri e ti è stato condiviso da un caregiver.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = code,
                            onValueChange = { input ->
                                code = input.uppercase().filter { it.isLetterOrDigit() }.take(8)
                                if (state is RedeemInvitationUiState.Error) viewModel.reset()
                            },
                            label = { Text("Codice (8 caratteri)") },
                            singleLine = true,
                            textStyle = TextStyle(fontFamily = FontFamily.Monospace),
                            keyboardOptions =
                                KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    keyboardType = KeyboardType.Ascii,
                                    imeAction = ImeAction.Done,
                                ),
                            keyboardActions = KeyboardActions(onDone = { viewModel.lookup(code) }),
                            isError = state is RedeemInvitationUiState.Error,
                            supportingText =
                                if (state is RedeemInvitationUiState.Error) {
                                    { Text(state.message, color = MaterialTheme.colorScheme.error) }
                                } else {
                                    null
                                },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = { viewModel.lookup(code) },
                            enabled = code.length == 8,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Continua")
                        }
                    }
                }

                is RedeemInvitationUiState.Loading -> CircularProgressIndicator()

                is RedeemInvitationUiState.Preview -> {
                    val inv = state.invitation
                    val remaining = formatRemaining(inv.expiresAt)
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "${inv.createdByName.ifBlank { "Un caregiver" }} ti invita a collaborare su",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = inv.targetName,
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                            )
                        }
                        Text(
                            text =
                                "Potrai vedere e registrare attività, terapie e dosi.\n" +
                                    "Il tuo nome (${state.userName}) e la tua email (${state.userEmail}) " +
                                    "saranno visibili a chi ti ha invitato." +
                                    (remaining?.let { "\nInvito valido ancora $it." } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = viewModel::confirm, modifier = Modifier.fillMaxWidth()) {
                            Text("Accetta")
                        }
                        OutlinedButton(onClick = viewModel::reset, modifier = Modifier.fillMaxWidth()) {
                            Text("Rifiuta")
                        }
                    }
                }

                is RedeemInvitationUiState.Success -> {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "✓ Accesso concesso!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Sei ora un caregiver di \"${state.invitation.targetName}\".",
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
                            Text("Torna alla Home")
                        }
                    }
                }
            }
        }
    }
}
