package com.fpculcasi.carezze.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import java.time.Instant

object WidgetRefresher {
    /**
     * Forza il ricalcolo del countdown di tutti i Widget Terapia: `updateAll` da solo non basta perché la sessione
     * Glance ricompone solo se lo stato cambia, quindi si incrementa REFRESH_TICK.
     */
    suspend fun refreshTherapyWidgets(context: Context) {
        val widget = TherapyWidget()
        val tick = Instant.now().epochSecond
        GlanceAppWidgetManager(context).getGlanceIds(TherapyWidget::class.java).forEach { glanceId ->
            updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                prefs.toMutablePreferences().apply { this[WidgetKeys.REFRESH_TICK] = tick }
            }
            widget.update(context, glanceId)
        }
    }
}
