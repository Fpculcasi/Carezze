package com.fpculcasi.carezze.ui.invitation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal const val ACCOUNT_REQUIRED_TITLE = "Serve un account con email"

/** Messaggio unico (D-21): ospite non può né condividere né accettare inviti. */
internal const val ACCOUNT_REQUIRED_MESSAGE =
    "Come ospite non puoi condividere una Persona né accettare inviti: " +
        "chi condivide deve poter riconoscere con chi lo sta facendo. " +
        "Registrati o accedi per collegare il tuo account a un'email."

/** Dialog mostrato all'ospite che tenta di condividere: spiega il perché e porta a Registrati/Accedi. */
@Composable
fun AccountRequiredDialog(
    onRegister: () -> Unit,
    onLogin: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ACCOUNT_REQUIRED_TITLE) },
        text = { Text(ACCOUNT_REQUIRED_MESSAGE) },
        confirmButton = {
            Row {
                TextButton(onClick = onLogin) { Text("Accedi") }
                TextButton(onClick = onRegister) { Text("Registrati") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } },
    )
}

/** Avviso fisso (Profilo ospite): stesso messaggio, senza azioni. */
@Composable
fun AccountRequiredNotice(modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Condivisione e inviti",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = ACCOUNT_REQUIRED_MESSAGE,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
