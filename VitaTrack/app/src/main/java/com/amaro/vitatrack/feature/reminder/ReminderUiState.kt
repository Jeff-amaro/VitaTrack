package com.amaro.vitatrack.feature.reminder

import com.amaro.vitatrack.core.notification.ReminderNotificationStatus
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.validation.ReminderValidator
import java.util.Locale

data class ReminderUiState(

    val settings: ReminderSettings =
        ReminderSettings.default(),

    val draftEnabled: Boolean = false,

    val draftHour: Int =
        ReminderSettings.DEFAULT_HOUR,

    val draftMinute: Int =
        ReminderSettings.DEFAULT_MINUTE,

    val draftWeightReminderEnabled: Boolean =
        false,

    val notificationStatus:
    ReminderNotificationStatus? = null,

    val nextTriggerMillis: Long? = null,

    val isLoading: Boolean = true,

    val isSaving: Boolean = false,

    val isSynchronizing: Boolean = false,

    val loadError: String? = null,

    val actionError: String? = null,

    val scheduleError: String? = null,

    val successMessage: String? = null

) {

    val isReady: Boolean
        get() = !isLoading &&
                loadError == null

    val isBusy: Boolean
        get() = isLoading ||
                isSaving ||
                isSynchronizing

    val hasChanges: Boolean
        get() = draftEnabled != settings.enabled ||
                draftHour != settings.hour ||
                draftMinute != settings.minute ||
                draftWeightReminderEnabled !=
                settings.weightReminderEnabled

    val timeError: String?
        get() = ReminderValidator.validateTime(
            draftHour,
            draftMinute
        )

    val formattedDraftTime: String
        get() = if (timeError == null) {

            String.format(
                Locale.ROOT,
                "%02d:%02d",
                draftHour,
                draftMinute
            )

        } else {

            "--:--"
        }

    val notificationsAvailable: Boolean
        get() = notificationStatus ==
                ReminderNotificationStatus.AVAILABLE

    val needsPermission: Boolean
        get() = notificationStatus ==
                ReminderNotificationStatus.PERMISSION_REQUIRED

    val notificationsBlocked: Boolean
        get() = notificationStatus ==
                ReminderNotificationStatus.APP_BLOCKED ||
                notificationStatus ==
                ReminderNotificationStatus.CHANNEL_BLOCKED

    val notificationStatusMessage: String
        get() = when (notificationStatus) {

            ReminderNotificationStatus.AVAILABLE ->
                "Notificaciones disponibles"

            ReminderNotificationStatus.PERMISSION_REQUIRED ->
                "Debes permitir las notificaciones"

            ReminderNotificationStatus.APP_BLOCKED ->
                "Las notificaciones de VitaTrack están bloqueadas"

            ReminderNotificationStatus.CHANNEL_BLOCKED ->
                "El canal de recordatorios está bloqueado"

            null ->
                "Estado de notificaciones no disponible"
        }

    val canEdit: Boolean
        get() = isReady &&
                !isBusy

    val canSave: Boolean
        get() = canEdit &&
                hasChanges &&
                timeError == null &&
                (
                        (
                                !draftEnabled &&
                                        !draftWeightReminderEnabled
                                ) ||
                                notificationsAvailable
                        )

    val canCancelChanges: Boolean
        get() = canEdit &&
                hasChanges

    val canRetryLoading: Boolean
        get() = !isBusy &&
                loadError != null

    val canRetryScheduling: Boolean
        get() = isReady &&
                !isBusy &&
                !hasChanges &&
                scheduleError != null

    val canRequestPermission: Boolean
        get() = canEdit &&
                draftEnabled &&
                needsPermission

    val canOpenNotificationSettings: Boolean
        get() = canEdit &&
                (
                        needsPermission ||
                                notificationsBlocked
                        )
}