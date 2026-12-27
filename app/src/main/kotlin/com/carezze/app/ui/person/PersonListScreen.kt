package com.fpculcasi.carezze.ui.person

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.domain.model.MemberRole
import com.fpculcasi.carezze.domain.model.Person
import com.fpculcasi.carezze.ui.components.PersonAvatar
import com.fpculcasi.carezze.ui.theme.BrandShapes
import com.fpculcasi.carezze.ui.theme.CarezzeTheme
import com.fpculcasi.carezze.ui.theme.personColor

@Composable
fun PersonListScreen(
    onNavigateToPerson: (String) -> Unit,
    viewModel: PersonViewModel = hiltViewModel(),
) {
    val persons by viewModel.persons.collectAsState()
    val personColors by viewModel.personColors.collectAsState()
    PersonListContent(
        persons = persons,
        personColors = personColors,
        onNavigateToPerson = onNavigateToPerson,
        onCreatePerson = { name, nick -> viewModel.createPerson(name, nick) },
        onDeletePerson = viewModel::deletePerson,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PersonListContent(
    persons: List<Person>,
    personColors: Map<String, Int>,
    onNavigateToPerson: (String) -> Unit,
    onCreatePerson: (String, String?) -> Unit,
    onDeletePerson: (String) -> Unit,
) {
    var personToDelete by remember { mutableStateOf<Person?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newNickname by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Persone") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(painterResource(R.drawable.outline_add_24), contentDescription = "Aggiungi Persona")
            }
        },
    ) { padding ->
        if (persons.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text("Nessuna persona. Premi + per aggiungerne una.")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(persons, key = { it.id }) { person ->
                    PersonItem(
                        person = person,
                        colorIndex = personColors[person.id] ?: 0,
                        onClick = { onNavigateToPerson(person.id) },
                        onDelete = { personToDelete = person },
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                newName = ""
                newNickname = ""
            },
            title = { Text("Nuova Persona") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nome *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newNickname,
                        onValueChange = { newNickname = it },
                        label = { Text("Soprannome") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreatePerson(newName.trim(), newNickname.trim().takeIf { it.isNotBlank() })
                        showCreateDialog = false
                        newName = ""
                        newNickname = ""
                    },
                    enabled = newName.isNotBlank(),
                ) { Text("Crea") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateDialog = false
                    newName = ""
                    newNickname = ""
                }) { Text("Annulla") }
            },
        )
    }

    personToDelete?.let { person ->
        AlertDialog(
            onDismissRequest = { personToDelete = null },
            title = { Text("Elimina Persona") },
            text = { Text("Eliminare ${person.name}? L'operazione non è reversibile.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeletePerson(person.id)
                    personToDelete = null
                }) { Text("Elimina") }
            },
            dismissButton = {
                TextButton(onClick = { personToDelete = null }) { Text("Annulla") }
            },
        )
    }
}

@Composable
private fun PersonItem(
    person: Person,
    colorIndex: Int,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clickable(onClick = onClick),
        shape = BrandShapes.Tile,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = { Text(person.name, fontWeight = FontWeight.Bold) },
            supportingContent = person.nickname?.let { { Text(it) } },
            leadingContent = { PersonAvatar(initial = person.name, color = personColor(colorIndex)) },
            trailingContent = {
                IconButton(onClick = onDelete) {
                    Icon(painterResource(R.drawable.outline_delete_24), contentDescription = "Elimina")
                }
            },
        )
    }
}

private val previewPersons =
    listOf(
        Person("1", "Vittoria", "Vicky", "uid1", mapOf("uid1" to MemberRole.OWNER)),
        Person("2", "Christian", null, "uid1", mapOf("uid1" to MemberRole.OWNER)),
    )

@PreviewLightDark
@Composable
private fun PersonListContentPreview() {
    CarezzeTheme {
        PersonListContent(
            persons = previewPersons,
            personColors = mapOf("1" to 0, "2" to 4),
            onNavigateToPerson = {},
            onCreatePerson = { _, _ -> },
            onDeletePerson = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun PersonListContentEmptyPreview() {
    CarezzeTheme {
        PersonListContent(
            persons = emptyList(),
            personColors = emptyMap(),
            onNavigateToPerson = {},
            onCreatePerson = { _, _ -> },
            onDeletePerson = {},
        )
    }
}
