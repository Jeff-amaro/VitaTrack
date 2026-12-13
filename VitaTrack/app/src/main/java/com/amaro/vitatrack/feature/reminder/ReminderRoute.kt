package com.amaro.vitatrack.feature.reminder

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amaro.vitatrack.core.notification.ReminderNotificationStatus
import com.amaro.vitatrack.core.notification.ReminderNotifier

@Composable
fun ReminderRoute(
    reminderViewModel: ReminderViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    val lifecycleOwner =
        LocalLifecycleOwner.current

    val uiState by reminderViewModel.uiState
        .collectAsStateWithLifecycle()

    // SOLICITUD DEL PERMISO

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) {

            reminderViewModel
                .refreshNotificationStatus()
        }

    // ACTUALIZAR EL PERMISO AL REGRESAR A LA APP

    DisposableEffect(
        lifecycleOwner,
        reminderViewModel
    ) {

        val observer =
            LifecycleEventObserver { _, event ->

                if (event == Lifecycle.Event.ON_RESUME) {

                    reminderViewModel
                        .refreshNotificationStatus()
                }
            }

        lifecycleOwner.lifecycle.addObserver(
            observer
        )

        onDispose {

            lifecycleOwner.lifecycle.removeObserver(
                observer
            )
        }
    }

    val handleBack: () -> Unit = {

        if (!uiState.isSaving &&
            !uiState.isSynchronizing
        ) {

            reminderViewModel.cancelChanges()

            onBack()
        }
    }

    BackHandler(
        enabled = true,
        onBack = handleBack
    )

    ReminderScreen(
        uiState = uiState,

        onEnabledChange =
            reminderViewModel::onEnabledChange,

        onSelectTime = {

            TimePickerDialog(
                context,
                { _, hour, minute ->

                    reminderViewModel.onTimeChange(
                        hour = hour,
                        minute = minute
                    )
                },
                uiState.draftHour,
                uiState.draftMinute,
                true
            ).show()
        },

        onRequestPermission = {

            if (
                Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU
            ) {

                permissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )

            } else {

                reminderViewModel
                    .refreshNotificationStatus()
            }
        },

        onOpenSettings = {

            val intent = when {

                Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.O &&
                        uiState.notificationStatus ==
                        ReminderNotificationStatus.CHANNEL_BLOCKED -> {

                    Intent(
                        Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS
                    ).apply {

                        putExtra(
                            Settings.EXTRA_APP_PACKAGE,
                            context.packageName
                        )

                        putExtra(
                            Settings.EXTRA_CHANNEL_ID,
                            ReminderNotifier.CHANNEL_ID
                        )
                    }
                }

                Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.O -> {

                    Intent(
                        Settings.ACTION_APP_NOTIFICATION_SETTINGS
                    ).apply {

                        putExtra(
                            Settings.EXTRA_APP_PACKAGE,
                            context.packageName
                        )
                    }
                }

                else -> {

                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                    ).apply {

                        data = Uri.parse(
                            "package:${context.packageName}"
                        )
                    }
                }
            }

            try {

                context.startActivity(intent)

            } catch (_: Exception) {

                Toast.makeText(
                    context,
                    "No se pudieron abrir los ajustes de Android.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },

        onSave =
            reminderViewModel::saveSettings,

        onCancelChanges =
            reminderViewModel::cancelChanges,

        onRetryLoading =
            reminderViewModel::retryLoading,

        onRetryScheduling =
            reminderViewModel::retryScheduling,

        onDismissSuccess =
            reminderViewModel::clearSuccessMessage,

        onDismissError =
            reminderViewModel::clearActionError,

        onBack = handleBack,

        modifier = modifier
    )
}