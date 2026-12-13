package com.amaro.vitatrack.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.amaro.vitatrack.data.local.preferences.ReminderPreferences
import com.amaro.vitatrack.data.repository.ReminderRepositoryImpl
import com.amaro.vitatrack.domain.util.ReminderTimeCalculator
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

        val action =
            intent.action ?: return

        val isReminder =
            action == ReminderScheduler.ACTION_REMINDER

        val isReschedule =
            action == Intent.ACTION_BOOT_COMPLETED ||
                    action == Intent.ACTION_TIME_CHANGED ||
                    action == Intent.ACTION_TIMEZONE_CHANGED ||
                    action == Intent.ACTION_MY_PACKAGE_REPLACED

        if (!isReminder && !isReschedule) {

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

        CoroutineScope(
            Dispatchers.IO
        ).launch {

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
                                ReminderScheduler(
                                    appContext
                                )

                            val notifier =
                                ReminderNotifier(
                                    appContext
                                )

                            val settings =
                                repository
                                    .observeSettings()
                                    .first()

                            if (!settings.enabled) {

                                scheduler.cancel()

                                return@withLock
                            }

                            val nowMillis =
                                System.currentTimeMillis()

                            if (isReminder) {

                                val matchesSettings =
                                    settings.hour ==
                                            scheduledHour &&
                                            settings.minute ==
                                            scheduledMinute

                                val validDelivery =
                                    ReminderTimeCalculator
                                        .isDeliveryAllowed(
                                            scheduledMillis,
                                            nowMillis
                                        )

                                if (
                                    matchesSettings &&
                                    validDelivery &&
                                    notifier.canShowNotifications()
                                ) {

                                    notifier.showReminder()
                                }
                            }

                            // Programar la siguiente fecha.

                            scheduler.schedule(
                                settings = settings,
                                nowMillis = nowMillis
                            )
                        }
                }

            } catch (exception: Exception) {

                Log.e(

                    "ReminderReceiver",

                    "No se pudo gestionar el recordatorio",

                    exception
                )

            } finally {

                pendingResult.finish()
            }
        }
    }
}