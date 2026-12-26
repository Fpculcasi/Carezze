package com.fpculcasi.carezze.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.MealType
import java.time.Instant

/** Esito di un'azione Widget → feedback mostrato nell'ultima riga. */
private suspend fun Context.recordFeedback(
    glanceId: GlanceId,
    result: Result<Unit>,
    successLabel: String,
) {
    val label = if (result.isSuccess) successLabel else getString(R.string.widget_error)
    WidgetStateStore.saveFeedback(this, glanceId, WidgetFeedback(label, Instant.now().epochSecond))
}

class LogDiaperAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val type = parameters[TYPE]?.let { runCatching { DiaperType.valueOf(it) }.getOrNull() } ?: return
        val config = WidgetStateStore.read(context, glanceId).toWidgetConfig() ?: return
        val result = widgetEntryPoint(context).actionHandler().logDiaper(config.personId, type)
        context.recordFeedback(glanceId, result, context.getString(R.string.widget_logged, diaperLabel(context, type)))
        DiaperWidget().update(context, glanceId)
    }

    private fun diaperLabel(
        context: Context,
        type: DiaperType,
    ): String =
        context.getString(
            when (type) {
                DiaperType.WET -> R.string.widget_diaper_wet
                DiaperType.DIRTY -> R.string.widget_diaper_dirty
                else -> R.string.widget_diaper_both
            },
        )

    companion object {
        val TYPE = ActionParameters.Key<String>("diaper_type")
    }
}

class LogMealAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val type = parameters[TYPE]?.let { runCatching { MealType.valueOf(it) }.getOrNull() } ?: return
        val config = WidgetStateStore.read(context, glanceId).toWidgetConfig() ?: return
        val result = widgetEntryPoint(context).actionHandler().logMeal(config.personId, type)
        context.recordFeedback(glanceId, result, context.getString(R.string.widget_logged, mealLabel(context, type)))
        MealWidget().update(context, glanceId)
    }

    private fun mealLabel(
        context: Context,
        type: MealType,
    ): String =
        context.getString(
            when (type) {
                MealType.BREAST -> R.string.widget_meal_breast
                MealType.FORMULA -> R.string.widget_meal_formula
                MealType.SOLID -> R.string.widget_meal_solid
            },
        )

    companion object {
        val TYPE = ActionParameters.Key<String>("meal_type")
    }
}

class MarkTakenAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val medicationId = parameters[MEDICATION_ID] ?: return
        val scheduledEpoch = parameters[SCHEDULED_EPOCH] ?: return
        val config = WidgetStateStore.read(context, glanceId).toWidgetConfig() ?: return
        val therapyId = config.therapyId ?: return
        val result =
            widgetEntryPoint(context)
                .actionHandler()
                .markTaken(config.personId, therapyId, medicationId, Instant.ofEpochSecond(scheduledEpoch))
        context.recordFeedback(
            glanceId,
            result,
            context.getString(R.string.widget_logged, context.getString(R.string.widget_taken)),
        )
        TherapyWidget().update(context, glanceId)
    }

    companion object {
        val MEDICATION_ID = ActionParameters.Key<String>("medication_id")
        val SCHEDULED_EPOCH = ActionParameters.Key<Long>("scheduled_epoch")
    }
}
