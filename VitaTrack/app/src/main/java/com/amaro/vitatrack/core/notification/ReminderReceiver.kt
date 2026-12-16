package com.amaro.vitatrack.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.preferences.ReminderPreferences
import com.amaro.vitatrack.data.repository.ReminderRepositoryImpl
import com.amaro.vitatrack.data.repository.WeightRepositoryImpl
import com.amaro.vitatrack.domain.util.ReminderTimeCalculator
import com.amaro.vitatrack.domain.weight.WeightReminderMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val action = intent.action ?: return

        val isReminder =
            action == ReminderScheduler.ACTION_REMINDER

        val isWeightReminder =
            action ==
                    ReminderScheduler.ACTION_WEIGHT_REMINDER

        val isReschedule =
            action == Intent.ACTION_BOOT_COMPLETED ||
                    action == Intent.ACTION_TIME_CHANGED ||
                    action == Intent.ACTION_TIMEZONE_CHANGED ||
                    action == Intent.ACTION_MY_PACKAGE_REPLACED

        if (!isReminder &&
            !isWeightReminder &&
            !isReschedule
        ) {
            return
        }

        val appContext =
            context.applicationContext

        val scheduledHour =
            intent.getIntExtra(
                ReminderScheduler.EXTRA_HOUR,
                -1
            )

        val scheduledMinute =
            intent.getIntExtra(
                ReminderScheduler.EXTRA_MINUTE,
                -1
            )

        val scheduledMillis =
            intent.getLongExtra(
                ReminderScheduler.EXTRA_TRIGGER_MILLIS,
                -1L
            )

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {

            try {

                withTimeout(8000L) {

                    ReminderScheduler.operationMutex
                        .withLock {

                            val repository =
                                ReminderRepositoryImpl(
                                    ReminderPreferences(
                                        appContext
                                    )
                                )

                            val scheduler =
                                ReminderScheduler(appContext)

                            val notifier =
                                ReminderNotifier(appContext)

                            val settings =
                                repository
                                    .observeSettings()
                                    .first()

                            if (!settings.enabled &&
                                !settings
                                    .weightReminderEnabled
                            ) {

                                scheduler.cancel()

                                return@withLock
                            }

                            val nowMillis =
                                System.currentTimeMillis()

                            if (isReminder) {

                                val matchesSettings =
                                    settings.hour == scheduledHour &&
                                            settings.minute == scheduledMinute

                                val validDelivery =
                                    ReminderTimeCalculator
                                        .isDeliveryAllowed(
                                            scheduledMillis,
                                            nowMillis
                                        )

                                if (
                                    settings.enabled &&
                                    matchesSettings &&
                                    validDelivery &&
                                    notifier.canShowNotifications()
                                ) {

                                    notifier.showReminder()
                                }
                            }

                            if (isWeightReminder) {

                                val validDelivery =
                                    ReminderTimeCalculator
                                        .isDeliveryAllowed(
                                            scheduledMillis,
                                            nowMillis
                                        )

                                if (
                                    settings
                                        .weightReminderEnabled &&
                                    validDelivery &&
                                    notifier
                                        .canShowNotifications()
                                ) {

                                    val message = runCatching {

                                        val repository =
                                            WeightRepositoryImpl(
                                                VitaTrackDatabase
                                                    .getInstance(
                                                        appContext
                                                    )
                                                    .weightRecordDao()
                                            )

                                        WeightReminderMessage
                                            .build(
                                                records =
                                                    repository
                                                        .observeAll()
                                                        .first(),

                                                nowMillis =
                                                    nowMillis
                                            )

                                    }.getOrElse {

                                        "Es un buen momento para " +
                                                "registrar tu peso y ver " +
                                                "tu resumen semanal."
                                    }

                                    notifier
                                        .showWeightReminder(
                                            message
                                        )
                                }
                            }

                            scheduler.schedule(
                                settings = settings,
                                nowMillis = nowMillis
                            )
                        }
                }

            } catch (_: Exception) {

                Log.e(
                    "ReminderReceiver",
                    "No se pudo gestionar el recordatorio"
                )

            } finally {

                pendingResult.finish()
            }
        }
    }
}