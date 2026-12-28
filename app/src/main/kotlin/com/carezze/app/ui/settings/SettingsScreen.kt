package com.fpculcasi.carezze.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpculcasi.carezze.BuildConfig
import com.fpculcasi.carezze.domain.model.Language
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.ThemeMode
import com.fpculcasi.carezze.ui.theme.BrandShapes
import com.fpculcasi.carezze.ui.theme.CarezzeTheme

@Composable
fun SettingsScreen(
    onNavigateToPrivacy: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val user by viewModel.settingsState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    SettingsContent(
        themeMode = themeMode,
        onThemeModeChange = viewModel::setThemeMode,
        language = user?.language ?: Language.IT,
        temperatureUnit = user?.temperatureUnit ?: TemperatureUnit.C,
        quietHoursStart = user?.quietHoursStart ?: "22:00",
        quietHoursEnd = user?.quietHoursEnd ?: "07:00",
        onLanguageChange = viewModel::setLanguage,
        onTemperatureUnitChange = viewModel::setTemperatureUnit,
        onQuietHoursStartChange = viewModel::setQuietHoursStart,
        onQuietHoursEndChange = viewModel::setQuietHoursEnd,
        onNavigateToPrivacy = onNavigateToPrivacy,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    language: Language,
    temperatureUnit: TemperatureUnit,
    quietHoursStart: String,
    quietHoursEnd: String,
    onLanguageChange: (Language) -> Unit,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onQuietHoursStartChange: (String) -> Unit,
    onQuietHoursEndChange: (String) -> Unit,
    onNavigateToPrivacy: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Impostazioni") })
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = BrandShapes.Card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ThemeModeSelector(selected = themeMode, onSelected = onThemeModeChange)

                    SettingDropdown(
                        label = "Lingua",
                        options = Language.entries.map { it.name },
                        selected = language.name,
                        onSelected = { onLanguageChange(Language.valueOf(it)) },
                    )

                    SettingDropdown(
                        label = "Unità temperatura",
                        options = TemperatureUnit.entries.map { it.name },
                        selected = temperatureUnit.name,
                        onSelected = { onTemperatureUnitChange(TemperatureUnit.valueOf(it)) },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingDropdown(
                            label = "Silenzio da",
                            options = quietHourOptions(),
                            selected = quietHoursStart,
                            onSelected = onQuietHoursStartChange,
                            modifier = Modifier.weight(1f),
                        )
                        Text(modifier = Modifier.padding(horizontal = 8.dp), text = "—")
                        SettingDropdown(
                            label = "a",
                            options = quietHourOptions(),
                            selected = quietHoursEnd,
                            onSelected = onQuietHoursEndChange,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            HorizontalDivider()

            TextButton(
                onClick = onNavigateToPrivacy,
                modifier = Modifier.align(Alignment.Start),
            ) {
                Text("Privacy & Dati")
            }

            Text(
                "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                modifier =
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(12.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingDropdown(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier =
                Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeSelector(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
) {
    val options =
        listOf(
            ThemeMode.SYSTEM to "Sistema",
            ThemeMode.LIGHT to "Chiaro",
            ThemeMode.DARK to "Scuro",
        )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tema", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (mode, label) ->
                SegmentedButton(
                    selected = mode == selected,
                    onClick = { onSelected(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                ) {
                    Text(label)
                }
            }
        }
    }
}

private fun quietHourOptions(): List<String> =
    (0..23).flatMap { h ->
        listOf("${"$h".padStart(2, '0')}:00", "${"$h".padStart(2, '0')}:30")
    }

@PreviewLightDark
@Composable
private fun SettingsContentPreview() {
    CarezzeTheme {
        SettingsContent(
            themeMode = ThemeMode.SYSTEM,
            onThemeModeChange = {},
            language = Language.IT,
            temperatureUnit = TemperatureUnit.C,
            quietHoursStart = "22:00",
            quietHoursEnd = "07:00",
            onLanguageChange = {},
            onTemperatureUnitChange = {},
            onQuietHoursStartChange = {},
            onQuietHoursEndChange = {},
            onNavigateToPrivacy = {},
        )
    }
}
