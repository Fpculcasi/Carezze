package com.fpculcasi.carezze.ui.invitation

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpculcasi.carezze.R
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateInvitationScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMembers: (personId: String) -> Unit,
    viewModel: GenerateInvitationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Condividi Persona") },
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
                is GenerateInvitationUiState.Loading -> CircularProgressIndicator()

                is GenerateInvitationUiState.Success -> {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Invita un caregiver",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val remaining by produceState(
                            initialValue = formatRemaining(state.invitation.expiresAt),
                            key1 = state.invitation.expiresAt,
                        ) {
                            while (true) {
                                value = formatRemaining(state.invitation.expiresAt)
                                delay(30_000)
                            }
                        }
                        Text(
                            text =
                                "Condividi il QR code o il codice testo.\n" +
                                    (remaining?.let { "Scade tra $it" } ?: "Codice scaduto") +
                                    " ed è monouso: può essere usato da una sola persona.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedCard {
                            Image(
                                bitmap = state.qrBitmap.asImageBitmap(),
                                contentDescription = "QR code invito",
                                modifier =
                                    Modifier
                                        .size(220.dp)
                                        .padding(16.dp),
                            )
                        }
                        Text(
                            text = state.invitation.code,
                            fontSize = 32.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val shareIntent =
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Ti invito su Carezze! Usa il codice: ${state.invitation.code}\n" +
                                                "Apri l'app → Riscatta Invito → inserisci il codice.",
                                        )
                                    }
                                context.startActivity(Intent.createChooser(shareIntent, "Condividi invito"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Condividi")
                        }
                        Text(
                            text = "⏳ In attesa che qualcuno lo usi…",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row {
                            TextButton(onClick = viewModel::generateInvitation) {
                                Text("Genera nuovo codice")
                            }
                            TextButton(onClick = { viewModel.cancelInvitation(onNavigateBack) }) {
                                Text("Annulla invito", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                is GenerateInvitationUiState.Accepted -> {
                    val inv = state.invitation
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "✓",
                            fontSize = 48.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${inv.usedByName ?: "Un utente"} ha accettato l'invito",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                        inv.usedByEmail?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        inv.usedAt?.let {
                            Text(
                                text = formatDateTime(it),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "Ora è Editor di \"${inv.targetName}\". Il codice non è più valido (monouso).",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onNavigateToMembers(inv.targetId) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Vedi membri")
                        }
                        TextButton(onClick = viewModel::generateInvitation) {
                            Text("Invita un'altra persona")
                        }
                    }
                }

                is GenerateInvitationUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Button(onClick = viewModel::generateInvitation) {
                            Text("Riprova")
                        }
                    }
                }
            }
        }
    }
}
