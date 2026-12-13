package com.amaro.vitatrack.core.notification

import android.content.Context
import com.amaro.vitatrack.domain.model.ReminderSettings

interface ReminderAlarmGateway {

    fun getStatus(): ReminderNotificationStatus

    fun applySettings(
        settings: ReminderSettings
    ): Long?
}

class AndroidReminderAlarmGateway(
    context: Context
) : ReminderAlarmGateway {

    private val notifier =
        ReminderNotifier(
            context.applicationContext
        )

    private val scheduler =
        ReminderScheduler(
            context.applicationContext
        )

    override fun getStatus():
            ReminderNotificationStatus {

        return notifier.getStatus()
    }

    override fun applySettings(
        settings: ReminderSettings
    ): Long? {

        return scheduler.schedule(
            settings = settings
        )
    }
}