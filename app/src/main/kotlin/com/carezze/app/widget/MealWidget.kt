package com.fpculcasi.carezze.widget

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.domain.model.MealType

/** Widget Pasto: seno / formula / solido per la Persona scelta. */
class MealWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val appWidgetId = WidgetStateStore.appWidgetId(context, id)

        provideContent {
            // Stato letto qui: provideGlance gira una volta per sessione, update() ricompone da currentState
            val prefs = currentState<Preferences>()
            val config = prefs.toWidgetConfig()
            val feedback = prefs.toWidgetFeedback()
            val ctx = LocalContext.current
            val kindLabel = ctx.getString(R.string.widget_meal_label)
            if (config == null) {
                UnconfiguredContent(appWidgetId, kindLabel)
            } else {
                WidgetScaffold(kindLabel, config.personName, emoji = "🍼") {
                    ActionRow(
                        listOf(
                            Triple(R.string.widget_meal_breast, "🤱", MealType.BREAST),
                            Triple(R.string.widget_meal_formula, "🍼", MealType.FORMULA),
                            Triple(R.string.widget_meal_solid, "🥣", MealType.SOLID),
                        ).map { (label, emoji, type) ->
                            TileSpec(
                                emoji = emoji,
                                label = ctx.getString(label),
                                action =
                                    actionRunCallback<LogMealAction>(
                                        actionParametersOf(
                                            LogMealAction.TYPE to type.name,
                                        ),
                                    ),
                            )
                        },
                    )
                    FeedbackLine(feedback)
                }
            }
        }
    }
}
