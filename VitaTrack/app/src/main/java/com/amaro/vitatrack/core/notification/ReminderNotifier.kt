package com.amaro.vitatrack.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.amaro.vitatrack.MainActivity
import com.amaro.vitatrack.R

enum class ReminderNotificationStatus {

    AVAILABLE,

    PERMISSION_REQUIRED,

    APP_BLOCKED,

    CHANNEL_BLOCKED
}

class ReminderNotifier(context: Context) {

    private val context =
        context.applicationContext

    private val notificationManager =
        requireNotNull(
            this.context.getSystemService(
                NotificationManager::class.java
            )
        )

    companion object {

        const val CHANNEL_ID =
            "vitatrack_reminders"

        const val CHANNEL_NAME =
            "Recordatorios personales"

        const val NOTIFICATION_ID = 1301

        const val WEIGHT_NOTIFICATION_ID = 1305

        private const val REQUEST_CODE = 1302

        private const val WEIGHT_REQUEST_CODE = 1306
    }

    fun createChannel() {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {

            val channel = NotificationChannel(

                CHANNEL_ID,

                CHANNEL_NAME,

                NotificationManager.IMPORTANCE_LOW
            ).apply {

                description =
                    "Recordatorios opcionales de VitaTrack"

                setShowBadge(false)

                enableVibration(false)
            }

            notificationManager
                .createNotificationChannel(channel)
        }
    }

    fun requiresRuntimePermission(): Boolean {

        return Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU
    }

    fun hasRuntimePermission(): Boolean {

        if (!requiresRuntimePermission()) {

            return true
        }

        return ContextCompat.checkSelfPermission(

            context,

            Manifest.permission.POST_NOTIFICATIONS

        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getStatus():
            ReminderNotificationStatus {

        if (!hasRuntimePermission()) {

            return ReminderNotificationStatus
                .PERMISSION_REQUIRED
        }

        if (
            !NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled()
        ) {

            return ReminderNotificationStatus
                .APP_BLOCKED
        }

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {

            createChannel()

            val channel =
                notificationManager
                    .getNotificationChannel(
                        CHANNEL_ID
                    )

            if (
                channel == null ||
                channel.importance ==
                NotificationManager.IMPORTANCE_NONE
            ) {

                return ReminderNotificationStatus
                    .CHANNEL_BLOCKED
            }
        }

        return ReminderNotificationStatus
            .AVAILABLE
    }

    fun canShowNotifications(): Boolean {

        return getStatus() ==
                ReminderNotificationStatus.AVAILABLE
    }

    fun showReminder(): Boolean {

        createChannel()

        if (!canShowNotifications()) {

            return false
        }

        val intent = Intent(
            context,
            MainActivity::class.java
        ).apply {

            flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent =
            PendingIntent.getActivity(

                context,

                REQUEST_CODE,

                intent,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )

                .setSmallIcon(
                    R.drawable.ic_notification
                )

                .setContentTitle(
                    "Tu espacio personal"
                )

                .setContentText(
                    "Puedes consultar tus registros de bienestar cuando lo desees."
                )

                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(
                            "Puedes consultar tus registros de bienestar cuando lo desees."
                        )
                )

                .setPriority(
                    NotificationCompat.PRIORITY_LOW
                )

                .setCategory(
                    NotificationCompat.CATEGORY_REMINDER
                )

                .setVisibility(
                    NotificationCompat.VISIBILITY_PRIVATE
                )

                .setContentIntent(pendingIntent)

                .setAutoCancel(true)

                .setOnlyAlertOnce(true)

                .build()

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            return false
        }

        return try {

            NotificationManagerCompat
                .from(context)
                .notify(
                    NOTIFICATION_ID,
                    notification
                )

            true

        } catch (_: SecurityException) {

            false
        }
    }

    fun showWeightReminder(
        message: String
    ): Boolean {

        createChannel()

        if (!canShowNotifications()) {

            return false
        }

        val intent = Intent(
            context,
            MainActivity::class.java
        ).apply {

            flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent =
            PendingIntent.getActivity(

                context,

                WEIGHT_REQUEST_CODE,

                intent,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )

                .setSmallIcon(
                    R.drawable.ic_notification
                )

                .setContentTitle(
                    "Tu resumen semanal de peso"
                )

                .setContentText(message)

                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(message)
                )

                .setPriority(
                    NotificationCompat.PRIORITY_LOW
                )

                .setCategory(
                    NotificationCompat.CATEGORY_REMINDER
                )

                .setVisibility(
                    NotificationCompat.VISIBILITY_PRIVATE
                )

                .setContentIntent(pendingIntent)

                .setAutoCancel(true)

                .setOnlyAlertOnce(true)

                .build()

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            return false
        }

        return try {

            NotificationManagerCompat
                .from(context)
                .notify(
                    WEIGHT_NOTIFICATION_ID,
                    notification
                )

            true

        } catch (_: SecurityException) {

            false
        }
    }

    fun cancelNotification() {

        NotificationManagerCompat
            .from(context)
            .cancel(NOTIFICATION_ID)
    }

    fun cancelWeightNotification() {

        NotificationManagerCompat
            .from(context)
            .cancel(WEIGHT_NOTIFICATION_ID)
    }
}