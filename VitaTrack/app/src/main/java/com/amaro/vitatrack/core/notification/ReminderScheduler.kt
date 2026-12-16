package com.amaro.vitatrack.core.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.util.ReminderTimeCalculator
import kotlinx.coroutines.sync.Mutex

class ReminderScheduler(context: Context) {

    private val context =
        context.applicationContext

    private val alarmManager =
        requireNotNull(
            this.context.getSystemService(
                AlarmManager::class.java
            )
        )

    companion object {

        const val ACTION_REMINDER =
            "com.amaro.vitatrack.ACTION_REMINDER"

        const val ACTION_WEIGHT_REMINDER =
            "com.amaro.vitatrack.ACTION_WEIGHT_REMINDER"

        const val EXTRA_HOUR =
            "reminder_hour"

        const val EXTRA_MINUTE =
            "reminder_minute"

        const val EXTRA_TRIGGER_MILLIS =
            "reminder_trigger_millis"

        const val REQUEST_CODE = 1303

        const val WEIGHT_REQUEST_CODE = 1304

        internal val operationMutex = Mutex()
    }

    fun schedule(
        settings: ReminderSettings,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {

        scheduleWeightReminder(
            settings = settings,
            nowMillis = nowMillis
        )

        if (!settings.enabled) {

            cancelDailyReminder()

            return null
        }

        val triggerMillis =
            ReminderTimeCalculator.nextTriggerMillis(
                settings = settings,
                nowMillis = nowMillis
            )

        val intent = createIntent().apply {

            putExtra(
                EXTRA_HOUR,
                settings.hour
            )

            putExtra(
                EXTRA_MINUTE,
                settings.minute
            )

            putExtra(
                EXTRA_TRIGGER_MILLIS,
                triggerMillis
            )
        }

        val pendingIntent =
            PendingIntent.getBroadcast(

                context,

                REQUEST_CODE,

                intent,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        alarmManager.setAndAllowWhileIdle(

            AlarmManager.RTC_WAKEUP,

            triggerMillis,

            pendingIntent
        )

        return triggerMillis
    }

    private fun scheduleWeightReminder(
        settings: ReminderSettings,
        nowMillis: Long
    ) {

        if (!settings.weightReminderEnabled) {

            cancelWeightReminder()

            return
        }

        val triggerMillis =
            ReminderTimeCalculator
                .nextWeightReminderMillis(
                    nowMillis = nowMillis
                )

        val intent = createWeightIntent().apply {

            putExtra(
                EXTRA_TRIGGER_MILLIS,
                triggerMillis
            )
        }

        val pendingIntent =
            PendingIntent.getBroadcast(

                context,

                WEIGHT_REQUEST_CODE,

                intent,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        alarmManager.setAndAllowWhileIdle(

            AlarmManager.RTC_WAKEUP,

            triggerMillis,

            pendingIntent
        )
    }

    fun cancel() {

        cancelDailyReminder()

        cancelWeightReminder()
    }

    private fun cancelDailyReminder() {

        val pendingIntent =
            PendingIntent.getBroadcast(

                context,

                REQUEST_CODE,

                createIntent(),

                PendingIntent.FLAG_NO_CREATE or
                        PendingIntent.FLAG_IMMUTABLE
            )

        pendingIntent?.let {

            alarmManager.cancel(it)

            it.cancel()
        }

        ReminderNotifier(context)
            .cancelNotification()
    }

    private fun cancelWeightReminder() {

        val pendingIntent =
            PendingIntent.getBroadcast(

                context,

                WEIGHT_REQUEST_CODE,

                createWeightIntent(),

                PendingIntent.FLAG_NO_CREATE or
                        PendingIntent.FLAG_IMMUTABLE
            )

        pendingIntent?.let {

            alarmManager.cancel(it)

            it.cancel()
        }

        ReminderNotifier(context)
            .cancelWeightNotification()
    }

    private fun createIntent(): Intent {

        return Intent(

            context,

            ReminderReceiver::class.java

        ).apply {

            action = ACTION_REMINDER
        }
    }

    private fun createWeightIntent(): Intent {

        return Intent(

            context,

            ReminderReceiver::class.java

        ).apply {

            action = ACTION_WEIGHT_REMINDER
        }
    }
}