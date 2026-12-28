package com.fpculcasi.carezze.widget

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition

/** Tipi di Widget; [receiverClassName] serve a riconoscere il provider dentro la config activity. */
enum class WidgetKind(
    val receiverClassName: String,
    val needsTherapy: Boolean,
) {
    THERAPY("com.fpculcasi.carezze.widget.TherapyWidgetReceiver", needsTherapy = true),
    DIAPER("com.fpculcasi.carezze.widget.DiaperWidgetReceiver", needsTherapy = false),
    MEAL("com.fpculcasi.carezze.widget.MealWidgetReceiver", needsTherapy = false),
    ;

    fun widget(): GlanceAppWidget =
        when (this) {
            THERAPY -> TherapyWidget()
            DIAPER -> DiaperWidget()
            MEAL -> MealWidget()
        }

    companion object {
        fun fromReceiver(className: String?): WidgetKind? = entries.firstOrNull { it.receiverClassName == className }
    }
}

/** Configurazione scelta al pinning: Persona (e Terapia per il Widget Terapia). */
data class WidgetConfig(
    val personId: String,
    val personName: String,
    val therapyId: String? = null,
    val therapyName: String? = null,
)

/** Ultima azione eseguita dal Widget (feedback visivo) — [at] in epoch second. */
data class WidgetFeedback(
    val label: String,
    val at: Long,
)

object WidgetKeys {
    val PERSON_ID = stringPreferencesKey("person_id")
    val PERSON_NAME = stringPreferencesKey("person_name")
    val THERAPY_ID = stringPreferencesKey("therapy_id")
    val THERAPY_NAME = stringPreferencesKey("therapy_name")
    val LAST_LABEL = stringPreferencesKey("last_label")
    val LAST_AT = longPreferencesKey("last_at")
    val REFRESH_TICK = longPreferencesKey("refresh_tick")
}

fun Preferences.toWidgetConfig(): WidgetConfig? {
    val personId = this[WidgetKeys.PERSON_ID] ?: return null
    return WidgetConfig(
        personId = personId,
        personName = this[WidgetKeys.PERSON_NAME].orEmpty(),
        therapyId = this[WidgetKeys.THERAPY_ID],
        therapyName = this[WidgetKeys.THERAPY_NAME],
    )
}

fun Preferences.toWidgetFeedback(): WidgetFeedback? {
    val label = this[WidgetKeys.LAST_LABEL] ?: return null
    val at = this[WidgetKeys.LAST_AT] ?: return null
    return WidgetFeedback(label, at)
}

/** Persistenza per-istanza (stato Glance Preferences) della [WidgetConfig] e del feedback. */
object WidgetStateStore {
    suspend fun read(
        context: Context,
        glanceId: GlanceId,
    ): Preferences = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)

    suspend fun saveConfig(
        context: Context,
        glanceId: GlanceId,
        config: WidgetConfig,
    ) {
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[WidgetKeys.PERSON_ID] = config.personId
                this[WidgetKeys.PERSON_NAME] = config.personName
                if (config.therapyId !=
                    null
                ) {
                    this[WidgetKeys.THERAPY_ID] = config.therapyId
                } else {
                    remove(WidgetKeys.THERAPY_ID)
                }
                if (config.therapyName != null) {
                    this[WidgetKeys.THERAPY_NAME] = config.therapyName
                } else {
                    remove(WidgetKeys.THERAPY_NAME)
                }
                remove(WidgetKeys.LAST_LABEL)
                remove(WidgetKeys.LAST_AT)
            }
        }
    }

    suspend fun saveFeedback(
        context: Context,
        glanceId: GlanceId,
        feedback: WidgetFeedback,
    ) {
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[WidgetKeys.LAST_LABEL] = feedback.label
                this[WidgetKeys.LAST_AT] = feedback.at
            }
        }
    }

    fun appWidgetId(
        context: Context,
        glanceId: GlanceId,
    ): Int = GlanceAppWidgetManager(context).getAppWidgetId(glanceId)
}
