package com.fpculcasi.carezze.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fpculcasi.carezze.data.local.db.dao.MedicationLogDao
import com.fpculcasi.carezze.data.local.db.dao.TherapyDao
import com.fpculcasi.carezze.data.local.db.entity.TherapyEntity
import com.fpculcasi.carezze.widget.WidgetRefresher
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

const val TAG_MEDICATION_REMINDER = "medication_reminder"

@HiltWorker
class MedicationReminderWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters,
        private val therapyDao: TherapyDao,
        private val medicationLogDao: MedicationLogDao,
        private val notificationHelper: NotificationHelper,
    ) : CoroutineWorker(appContext, params) {
        private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        override suspend fun doWork(): Result {
            val zone = ZoneId.systemDefault()
            val now = LocalTime.now(zone)
            val today = LocalDate.now(zone)
            val windowEnd = now.plusMinutes(30)

            for (therapy in therapyDao.getActiveTherapies()) {
                for (med in parseMedications(therapy.medicationsJson)) {
                    for (timeStr in med.scheduledTimes) {
                        val slot = dueSlot(timeStr, now, windowEnd, today, zone) ?: continue
                        remindIfUnconfirmed(therapy, med, timeStr, slot)
                    }
                }
            }
            // Aggiorna i Widget Terapia (countdown) ad ogni ciclo del worker
            runCatching { WidgetRefresher.refreshTherapyWidgets(applicationContext) }
            return Result.success()
        }

        /** L'istante di [timeStr] oggi se cade nella finestra [now, windowEnd], altrimenti null. */
        private fun dueSlot(
            timeStr: String,
            now: LocalTime,
            windowEnd: LocalTime,
            today: LocalDate,
            zone: ZoneId,
        ): Instant? {
            val scheduledTime = runCatching { LocalTime.parse(timeStr, timeFormatter) }.getOrNull() ?: return null
            if (scheduledTime.isBefore(now) || scheduledTime.isAfter(windowEnd)) return null
            return today.atTime(scheduledTime).atZone(zone).toInstant()
        }

        private suspend fun remindIfUnconfirmed(
            therapy: TherapyEntity,
            med: MedInfo,
            timeStr: String,
            slotInstant: Instant,
        ) {
            val confirmed =
                medicationLogDao.getConfirmedLogsInWindow(
                    therapyId = therapy.id,
                    medicationId = med.id,
                    from = slotInstant.epochSecond - 60,
                    to = slotInstant.epochSecond + 60,
                )
            if (confirmed.isNotEmpty()) return
            notificationHelper.postMedicationReminder(
                context = applicationContext,
                notificationId = abs((therapy.id + med.id + timeStr).hashCode()),
                personName = "Paziente",
                medicationName = med.name,
                therapyName = therapy.name,
                personId = therapy.personId,
                therapyId = therapy.id,
                medicationId = med.id,
                scheduledTimeEpoch = slotInstant.epochSecond,
            )
        }

        private data class MedInfo(
            val id: String,
            val name: String,
            val scheduledTimes: List<String>,
        )

        private fun parseMedications(medicationsJson: String): List<MedInfo> =
            runCatching {
                Json.parseToJsonElement(medicationsJson).jsonArray.mapNotNull { elem ->
                    val obj = elem.jsonObject
                    val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val name = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val times = obj["scheduledTimes"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
                    MedInfo(id, name, times)
                }
            }.getOrDefault(emptyList())

        companion object {
            fun computeDueDoses(
                scheduledTimes: List<String>,
                now: LocalTime,
                windowMinutes: Long = 30,
            ): List<String> {
                val formatter = DateTimeFormatter.ofPattern("HH:mm")
                val windowEnd = now.plusMinutes(windowMinutes)
                return scheduledTimes.filter { timeStr ->
                    runCatching { LocalTime.parse(timeStr, formatter) }
                        .getOrNull()
                        ?.let { !it.isBefore(now) && !it.isAfter(windowEnd) } == true
                }
            }
        }
    }
