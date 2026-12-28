package com.fpculcasi.carezze.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ColumnScope
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.fpculcasi.carezze.R
import java.time.Instant

/** Widget Terapia: countdown alla prossima dose + bottone "Preso". */
class TherapyWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val appWidgetId = WidgetStateStore.appWidgetId(context, id)
        val dataSource = widgetEntryPoint(context).dataSource()

        provideContent {
            // Stato letto qui: provideGlance gira una volta per sessione, update() ricompone da currentState
            val prefs = currentState<Preferences>()
            val config = prefs.toWidgetConfig()
            val feedback = prefs.toWidgetFeedback()
            val therapyId = config?.therapyId
            // Ricalcolato quando cambiano config, feedback (azione "Preso") o REFRESH_TICK (worker periodico)
            val loaded by produceState<DoseState?>(
                null,
                config?.personId,
                therapyId,
                feedback?.at,
                prefs[WidgetKeys.REFRESH_TICK],
            ) {
                val now = Instant.now()
                value =
                    if (config != null && therapyId != null) {
                        DoseState(dataSource.nextDose(config.personId, therapyId, now), now)
                    } else {
                        null
                    }
            }
            if (config == null || therapyId == null) {
                UnconfiguredContent(appWidgetId, LocalContext.current.getString(R.string.widget_therapy_label))
            } else {
                TherapyContent(config, loaded, feedback)
            }
        }
    }
}

private data class DoseState(
    val nextDose: NextDose?,
    val now: Instant,
)

@Composable
private fun TherapyContent(
    config: WidgetConfig,
    loaded: DoseState?,
    feedback: WidgetFeedback?,
) {
    val context = LocalContext.current
    val kind = "${context.getString(R.string.widget_therapy_label)} · ${config.therapyName.orEmpty()}"
    WidgetScaffold(kindLabel = kind, title = config.personName, emoji = "💊") {
        val nextDose = loaded?.nextDose
        val now = loaded?.now
        if (loaded == null) {
            // in caricamento: nessuna riga dose
        } else if (nextDose == null || now == null) {
            Text(
                text = context.getString(R.string.widget_no_dose),
                style = TextStyle(color = WidgetText.primary, fontSize = 13.sp),
            )
        } else {
            DoseRow(context, nextDose, now)
        }
        FeedbackLine(feedback)
    }
}

@Composable
private fun ColumnScope.DoseRow(
    context: Context,
    nextDose: NextDose,
    now: Instant,
) {
    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = GlanceModifier.defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${nextDose.medicationName} ${formatDosage(nextDose)}",
                style = TextStyle(color = WidgetText.muted, fontSize = 12.sp),
                maxLines = 1,
            )
            Text(
                text = WidgetFormatters.timeLabel(nextDose.scheduledAt),
                style =
                    TextStyle(
                        color = if (nextDose.isOverdue) WidgetText.overdue else WidgetText.primary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                maxLines = 1,
            )
            CountdownChip(countdownLabel(context, nextDose, now), nextDose.isOverdue)
        }
        Spacer(GlanceModifier.width(10.dp))
        PrimaryTile(
            label = context.getString(R.string.widget_taken),
            action =
                actionRunCallback<MarkTakenAction>(
                    actionParametersOf(
                        MarkTakenAction.MEDICATION_ID to nextDose.medicationId,
                        MarkTakenAction.SCHEDULED_EPOCH to nextDose.scheduledAt.epochSecond,
                    ),
                ),
        )
    }
}

private fun formatDosage(dose: NextDose): String {
    val amount = if (dose.dosage % 1.0 == 0.0) dose.dosage.toLong().toString() else dose.dosage.toString()
    return "$amount ${dose.dosageUnit}"
}

private fun countdownLabel(
    context: Context,
    dose: NextDose,
    now: Instant,
): String {
    val minutes = dose.minutesFrom(now)
    val duration = WidgetFormatters.durationLabel(minutes)
    return when {
        dose.isOverdue -> context.getString(R.string.widget_overdue, duration)
        minutes == 0L -> context.getString(R.string.widget_now)
        else -> context.getString(R.string.widget_in, duration)
    }
}
