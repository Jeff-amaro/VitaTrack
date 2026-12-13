package com.amaro.vitatrack

import android.Manifest
import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.core.notification.ReminderReceiver
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Suppress("DEPRECATION")
class VitaSecurityTest {

    private val context
        get() = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

    @Test
    fun application_disablesAutomaticBackup() {

        val applicationInfo =
            context.applicationInfo

        val allowsBackup =
            applicationInfo.flags and
                    ApplicationInfo.FLAG_ALLOW_BACKUP != 0

        assertFalse(
            "Las copias automáticas deben estar desactivadas",
            allowsBackup
        )
    }

    @Test
    fun application_doesNotRequestSensitivePermissions() {

        val packageInfo =
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_PERMISSIONS
            )

        val requestedPermissions =
            packageInfo.requestedPermissions
                ?.toSet()
                ?: emptySet()

        val unnecessaryPermissions = setOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.MANAGE_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO
        )

        val unexpectedPermissions =
            requestedPermissions.intersect(
                unnecessaryPermissions
            )

        assertTrue(
            "Permisos innecesarios: $unexpectedPermissions",
            unexpectedPermissions.isEmpty()
        )
    }

    @Test
    fun reminderReceiver_isNotExported() {

        val receiverInfo =
            context.packageManager.getReceiverInfo(
                ComponentName(
                    context,
                    ReminderReceiver::class.java
                ),
                0
            )

        assertFalse(
            "El receptor no debe estar exportado",
            receiverInfo.exported
        )

        assertTrue(
            receiverInfo.enabled
        )
    }
}