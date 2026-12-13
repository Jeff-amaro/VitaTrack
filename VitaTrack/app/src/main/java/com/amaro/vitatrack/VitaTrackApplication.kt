package com.amaro.vitatrack

import android.app.Application
import com.amaro.vitatrack.core.notification.ReminderNotifier

class VitaTrackApplication : Application() {

    override fun onCreate() {

        super.onCreate()

        ReminderNotifier(this)
            .createChannel()
    }
}