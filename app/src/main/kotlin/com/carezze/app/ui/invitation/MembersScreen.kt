package com.fpculcasi.carezze.ui.invitation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.domain.model.InvitationStatus
import com.fpculcasi.carezze.domain.model.MemberRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(
    onNavigateBack: () -> Unit,
    onNavigateToInvite: (personName: String) -> Unit,
    onNavigateToLogin: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
    viewModel: MembersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAccountRequired by remember { mutableStateOf(false) }
    var memberToRevoke by remember { mutableStateOf<String?>(null) }
    var inviteToCancel by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Membri — ${uiState.personName}") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(painterResource(R.drawable.baseline_arrow_back_24), contentDescription = "Indietro")
                    }
                },
            )
        },
    ) { padding ->
        if (uiState.members.isEmpty() && uiState.invites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Nessun membro condiviso.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { SectionLabel("Membri") }
                items(uiState.members, key = { "m-${it.userId}" }) { member ->
                    MemberRow(
                        member = member,
                        isCurrentUser = member.userId == uiState.currentUserId,
                        canRevoke = uiState.isOwner && member.role != MemberRole.OWNER,
                        onRevoke = { memberToRevoke = member.userId },
                    )
                }

                if (uiState.isOwner) {
                    item { SectionLabel("Inviti") }
                    if (uiState.invites.isEmpty()) {
                        item {
                            Text(
                                text = "Nessun invito generato.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    items(uiState.invites, key = { "i-${it.code}" }) { invite ->
                        InviteRow(invite = invite, onCancel = { inviteToCancel = invite.code })
                    }
                    item {
                        Button(
                            onClick = {
                                if (uiState.canUseInvitations) {
                                    onNavigateToInvite(uiState.personName)
                                } else {
                                    showAccountRequired = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        ) { Text("+ Nuovo invito") }
                    }
                }
            }
        }

        if (showAccountRequired) {
            AccountRequiredDialog(
                onRegister = {
                    showAccountRequired = false
                    onNavigateToRegister()
                },
                onLogin = {
                    showAccountRequired = false
                    onNavigateToLogin()
                },
                onDismiss = { showAccountRequired = false },
            )
        }

        memberToRevoke?.let { uid ->
            AlertDialog(
                onDismissRequest = { memberToRevoke = null },
                title = { Text("Revoca accesso") },
                text = { Text("Vuoi revocare l'accesso a questo membro? I suoi dati inseriti verranno eliminati.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.revokeAccess(uid)
                            memberToRevoke = null
                        },
                    ) { Text("Revoca", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { memberToRevoke = null }) { Text("Annulla") }
                },
            )
        }

        inviteToCancel?.let { code ->
            AlertDialog(
                onDismissRequest = { inviteToCancel = null },
                title = { Text("Annullare l'invito?") },
                text = { Text("Il codice $code smetterà di funzionare subito. Potrai generarne un altro.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.cancelInvitation(code)
                            inviteToCancel = null
                        },
                    ) { Text("Annulla invito", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { inviteToCancel = null }) { Text("Indietro") }
                },
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
    )
}

@Composable
private fun MemberRow(
    member: MemberItem,
    isCurrentUser: Boolean,
    canRevoke: Boolean,
    onRevoke: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text =
                        (member.displayName?.takeIf { it.isNotBlank() } ?: "Utente") +
                            if (isCurrentUser) " (tu)" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                member.email?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text =
                        if (member.role == MemberRole.OWNER) {
                            "Proprietario"
                        } else {
                            "Editor" + (member.acceptedAt?.let { " · accettato ${formatDateTime(it)}" } ?: "")
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (canRevoke) {
                TextButton(onClick = onRevoke) {
                    Text("Revoca", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun InviteRow(
    invite: InviteItem,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = invite.code,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                )
                val detail =
                    when (invite.status) {
                        InvitationStatus.PENDING ->
                            "Scade ${formatDateTime(invite.expiresAt)}"
                        InvitationStatus.ACCEPTED ->
                            "da ${invite.acceptedByName ?: "un utente"}" +
                                (invite.acceptedByEmail?.let { " ($it)" } ?: "") +
                                (invite.acceptedAt?.let { " · ${formatDateTime(it)}" } ?: "")
                        InvitationStatus.EXPIRED ->
                            "Scaduto il ${formatDateTime(invite.expiresAt)}"
                    }
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text =
                        when (invite.status) {
                            InvitationStatus.PENDING -> "In attesa"
                            InvitationStatus.ACCEPTED -> "Accettato"
                            InvitationStatus.EXPIRED -> "Scaduto"
                        },
                    style = MaterialTheme.typography.labelMedium,
                    color =
                        when (invite.status) {
                            InvitationStatus.ACCEPTED -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
                if (invite.status == InvitationStatus.PENDING) {
                    TextButton(onClick = onCancel) {
                        Text("Annulla", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
