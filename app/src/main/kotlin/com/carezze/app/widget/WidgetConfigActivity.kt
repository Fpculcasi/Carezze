package com.fpculcasi.carezze.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.lifecycleScope
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.data.local.PersonColorStore
import com.fpculcasi.carezze.domain.model.Person
import com.fpculcasi.carezze.domain.model.Therapy
import com.fpculcasi.carezze.domain.model.TherapyDuration
import com.fpculcasi.carezze.ui.components.PersonAvatar
import com.fpculcasi.carezze.ui.components.PillButton
import com.fpculcasi.carezze.ui.components.SelectableCard
import com.fpculcasi.carezze.ui.components.StepIndicator
import com.fpculcasi.carezze.ui.theme.BrandColors
import com.fpculcasi.carezze.ui.theme.BrandType
import com.fpculcasi.carezze.ui.theme.CarezzeTheme
import com.fpculcasi.carezze.ui.theme.personColor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Configurazione al pinning (e riconfigurazione): scelta della Persona e, per il Widget Terapia, della Terapia,
 * in due passi (Config 1 del design M8.7). Annullando l'activity (RESULT_CANCELED) Android non aggiunge il Widget.
 */
@AndroidEntryPoint
class WidgetConfigActivity : ComponentActivity() {
    @Inject lateinit var dataSource: WidgetDataSource

    @Inject lateinit var personColorStore: PersonColorStore

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId =
            intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                ?: AppWidgetManager.INVALID_APPWIDGET_ID
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))

        val provider = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)?.provider
        val kind = WidgetKind.fromReceiver(provider?.className)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID || kind == null) {
            finish()
            return
        }

        setContent {
            CarezzeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WidgetConfigScreen(
                        kind = kind,
                        dataSource = dataSource,
                        colorIndexOf = { personColorStore.observeColorIndex(it).first() },
                        onClose = ::finish,
                        onConfirm = { confirm(kind, it) },
                    )
                }
            }
        }
    }

    private fun confirm(
        kind: WidgetKind,
        config: WidgetConfig,
    ) {
        lifecycleScope.launch {
            val glanceId = GlanceAppWidgetManager(this@WidgetConfigActivity).getGlanceIdBy(appWidgetId)
            WidgetStateStore.saveConfig(this@WidgetConfigActivity, glanceId, config)
            kind.widget().update(this@WidgetConfigActivity, glanceId)
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
            finish()
        }
    }
}

private const val STEP_PERSON = 1
private const val STEP_THERAPY = 2

@Composable
private fun WidgetConfigScreen(
    kind: WidgetKind,
    dataSource: WidgetDataSource,
    colorIndexOf: suspend (String) -> Int,
    onClose: () -> Unit,
    onConfirm: (WidgetConfig) -> Unit,
) {
    var persons by remember { mutableStateOf<List<Person>?>(null) }
    var colorIndexes by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var therapies by remember { mutableStateOf<List<Therapy>?>(null) }
    var step by rememberSaveable { mutableIntStateOf(STEP_PERSON) }
    var personId by rememberSaveable { mutableStateOf<String?>(null) }
    var therapyId by rememberSaveable { mutableStateOf<String?>(null) }
    val totalSteps = if (kind.needsTherapy) 2 else 1

    LaunchedEffect(Unit) {
        val loaded = dataSource.persons()
        colorIndexes = loaded.associate { it.id to colorIndexOf(it.id) }
        persons = loaded
        if (personId == null) personId = loaded.firstOrNull()?.id
    }
    LaunchedEffect(step, personId) {
        val id = personId
        if (step == STEP_THERAPY && id != null) {
            therapies = null
            val loaded = dataSource.activeTherapies(id)
            therapies = loaded
            if (loaded.none { it.id == therapyId }) therapyId = loaded.firstOrNull()?.id
        }
    }
    BackHandler(enabled = step == STEP_THERAPY) { step = STEP_PERSON }

    val person = persons?.firstOrNull { it.id == personId }
    val therapy = therapies?.firstOrNull { it.id == therapyId }
    val isLastStep = step >= totalSteps

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        ConfigAppBar(isBack = step == STEP_THERAPY, onClick = {
            if (step ==
                STEP_THERAPY
            ) {
                step = STEP_PERSON
            } else {
                onClose()
            }
        })
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (totalSteps > 1) StepIndicator(step = step, total = totalSteps)
            if (step == STEP_PERSON) {
                StepHeader(
                    title = stringResource(R.string.widget_config_person_title),
                    subtitle =
                        stringResource(
                            if (kind.needsTherapy) {
                                R.string.widget_config_person_sub_therapy
                            } else {
                                R.string.widget_config_person_sub_log
                            },
                        ),
                )
                SelectionList(
                    items = persons,
                    empty = stringResource(R.string.widget_config_no_persons),
                    key = { it.id },
                ) { item ->
                    SelectableCard(
                        selected = item.id == personId,
                        onClick = { personId = item.id },
                        title = item.displayName(),
                        subtitle = if (item.nickname.isNullOrBlank()) null else item.name,
                    ) {
                        PersonAvatar(item.displayName(), personColor(colorIndexes[item.id] ?: 0))
                    }
                }
            } else {
                StepHeader(
                    title = stringResource(R.string.widget_config_therapy_title),
                    subtitle = stringResource(R.string.widget_config_therapy_sub, person?.displayName().orEmpty()),
                )
                SelectionList(
                    items = therapies,
                    empty = stringResource(R.string.widget_config_no_therapies),
                    key = { it.id },
                ) { item ->
                    SelectableCard(
                        selected = item.id == therapyId,
                        onClick = { therapyId = item.id },
                        title = item.name,
                        subtitle = item.summary(),
                    ) {
                        TherapyBadge()
                    }
                }
            }
        }
        PillButton(
            text = stringResource(if (isLastStep) R.string.widget_config_cta_add else R.string.widget_config_cta_next),
            enabled = if (step == STEP_PERSON) person != null else therapy != null,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            onClick = {
                when {
                    person == null -> Unit
                    step == STEP_PERSON && kind.needsTherapy -> step = STEP_THERAPY
                    step == STEP_PERSON -> onConfirm(WidgetConfig(person.id, person.displayName()))
                    therapy != null ->
                        onConfirm(
                            WidgetConfig(person.id, person.displayName(), therapy.id, therapy.name),
                        )
                }
            },
        )
    }
}

@Composable
private fun ConfigAppBar(
    isBack: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val dark = isSystemInDarkTheme()
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (dark) BrandColors.TonalSurfaceDark else BrandColors.TonalSurfaceLight)
                    .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (isBack) {
                Icon(painterResource(R.drawable.baseline_arrow_back_24), stringResource(R.string.widget_config_back))
            } else {
                Text("✕", fontSize = 16.sp)
            }
        }
        Text(stringResource(R.string.widget_config_title), style = BrandType.Title.copy(fontSize = 18.sp))
    }
}

@Composable
private fun StepHeader(
    title: String,
    subtitle: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
        Text(title, style = BrandType.Headline)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun <T> SelectionList(
    items: List<T>?,
    empty: String,
    key: (T) -> Any,
    row: @Composable (T) -> Unit,
) {
    when {
        items == null ->
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        items.isEmpty() -> Text(empty, style = MaterialTheme.typography.bodyMedium)
        else ->
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items, key = key) { row(it) }
            }
    }
}

@Composable
private fun TherapyBadge() {
    val dark = isSystemInDarkTheme()
    Box(
        modifier =
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (dark) BrandColors.SkyContainerDark else BrandColors.SkyContainerLight),
        contentAlignment = Alignment.Center,
    ) {
        Text("💊", fontSize = 20.sp, fontWeight = FontWeight.Normal)
    }
}

@Composable
private fun Therapy.summary(): String {
    val meds = pluralStringResource(R.plurals.widget_config_medications, medications.size, medications.size)
    val duration =
        when (val d = duration) {
            is TherapyDuration.Fixed -> stringResource(R.string.widget_config_duration_days, d.days)
            TherapyDuration.Indefinite -> stringResource(R.string.widget_config_duration_indefinite)
        }
    return "$meds · $duration"
}

private fun Person.displayName(): String = nickname?.takeIf { it.isNotBlank() } ?: name
