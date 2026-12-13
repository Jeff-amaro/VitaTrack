package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.core.notification.ReminderAlarmGateway
import com.amaro.vitatrack.core.notification.ReminderNotificationStatus
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.repository.ReminderRepository
import com.amaro.vitatrack.feature.reminder.ReminderUiState
import com.amaro.vitatrack.feature.reminder.ReminderViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class ReminderViewModelTest {

    private val store = ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore: ViewModelStore
                get() = store
        }

    private lateinit var repository:
            FakeReminderRepository

    private lateinit var gateway:
            FakeAlarmGateway

    private lateinit var viewModel:
            ReminderViewModel

    private fun onMainThread(
        action: () -> Unit
    ) {

        InstrumentationRegistry
            .getInstrumentation()
            .runOnMainSync {
                action()
            }
    }

    private fun createViewModel(
        settings: ReminderSettings =
            ReminderSettings.default(),

        status: ReminderNotificationStatus =
            ReminderNotificationStatus.AVAILABLE,

        failLoading: Boolean = false
    ) {

        onMainThread {

            repository =
                FakeReminderRepository(settings)

            repository.failNextLoad =
                failLoading

            gateway =
                FakeAlarmGateway(status)

            viewModel =
                ViewModelProvider(
                    owner,
                    ReminderViewModel.factory(
                        repository,
                        gateway
                    )
                )[ReminderViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (ReminderUiState) -> Boolean
    ): ReminderUiState {

        return runBlocking {

            withTimeout(10000L) {

                viewModel.uiState.first {
                    predicate(it)
                }
            }
        }
    }

    @After
    fun tearDown() {

        onMainThread {
            store.clear()
        }
    }

    @Test
    fun viewModel_loadsSettingsAndDiscardsDraft() {

        val expected = ReminderSettings(
            enabled = true,
            hour = 9,
            minute = 15
        )

        createViewModel(settings = expected)

        val ready = awaitState {
            it.isReady && !it.isBusy
        }

        assertEquals(expected, ready.settings)
        assertEquals("09:15", ready.formattedDraftTime)
        assertNotNull(ready.nextTriggerMillis)

        onMainThread {

            viewModel.onTimeChange(20, 30)

            viewModel.onEnabledChange(false)
        }

        assertTrue(
            viewModel.uiState.value.hasChanges
        )

        onMainThread {

            viewModel.cancelChanges()
        }

        val canceled =
            viewModel.uiState.value

        assertFalse(canceled.hasChanges)
        assertTrue(canceled.draftEnabled)
        assertEquals("09:15", canceled.formattedDraftTime)

        assertEquals(
            expected,
            repository.currentSettings
        )
    }

    @Test
    fun viewModel_blocksActivationWithoutPermission() {

        createViewModel(
            status =
                ReminderNotificationStatus.PERMISSION_REQUIRED
        )

        awaitState {
            it.isReady && !it.isBusy
        }

        onMainThread {

            viewModel.onEnabledChange(true)

            viewModel.saveSettings()
        }

        val blocked =
            viewModel.uiState.value

        assertTrue(blocked.needsPermission)
        assertFalse(blocked.canSave)
        assertNotNull(blocked.actionError)

        assertFalse(
            repository.currentSettings.enabled
        )

        onMainThread {

            gateway.currentStatus =
                ReminderNotificationStatus.AVAILABLE

            viewModel.refreshNotificationStatus()

            viewModel.saveSettings()
        }

        val saved = awaitState {
            !it.isBusy &&
                    it.settings.enabled &&
                    it.successMessage != null
        }

        assertTrue(saved.notificationsAvailable)
        assertTrue(repository.currentSettings.enabled)
        assertNotNull(saved.nextTriggerMillis)
    }

    @Test
    fun viewModel_schedulesAndCancelsReminder() {

        createViewModel()

        awaitState {
            it.isReady && !it.isBusy
        }

        onMainThread {

            viewModel.onEnabledChange(true)

            viewModel.onTimeChange(8, 30)

            viewModel.saveSettings()
        }

        val enabled = awaitState {
            !it.isBusy &&
                    it.settings.enabled &&
                    it.successMessage != null
        }

        assertEquals(
            "08:30",
            enabled.settings.formattedTime
        )

        assertNotNull(enabled.nextTriggerMillis)

        assertEquals(
            enabled.settings,
            gateway.lastAppliedSettings
        )

        // Incluso sin permiso, se debe poder desactivar.

        onMainThread {

            gateway.currentStatus =
                ReminderNotificationStatus.APP_BLOCKED

            viewModel.refreshNotificationStatus()

            viewModel.onEnabledChange(false)

            viewModel.saveSettings()
        }

        val disabled = awaitState {
            !it.isBusy &&
                    !it.settings.enabled &&
                    it.successMessage != null
        }

        assertFalse(repository.currentSettings.enabled)

        assertEquals(
            false,
            gateway.lastAppliedSettings?.enabled
        )

        assertNull(disabled.nextTriggerMillis)
    }

    @Test
    fun viewModel_rejectsInvalidReminderTime() {

        createViewModel()

        awaitState {
            it.isReady && !it.isBusy
        }

        onMainThread {

            viewModel.onEnabledChange(true)

            viewModel.onTimeChange(24, 60)

            viewModel.saveSettings()
        }

        val invalid =
            viewModel.uiState.value

        assertNotNull(invalid.timeError)
        assertFalse(invalid.canSave)

        assertEquals(
            ReminderSettings.default(),
            repository.currentSettings
        )
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        createViewModel(
            settings = ReminderSettings(
                enabled = true,
                hour = 18,
                minute = 0
            ),
            failLoading = true
        )

        val failed = awaitState {
            it.loadError != null && !it.isBusy
        }

        assertTrue(failed.canRetryLoading)

        onMainThread {

            viewModel.retryLoading()
        }

        val recovered = awaitState {
            it.isReady && !it.isBusy
        }

        assertNull(recovered.loadError)
        assertTrue(recovered.settings.enabled)

        assertEquals(
            "18:00",
            recovered.formattedDraftTime
        )
    }

    @Test
    fun viewModel_recoversFromSaveAndSchedulingErrors() {

        createViewModel()

        awaitState {
            it.isReady && !it.isBusy
        }

        onMainThread {

            repository.failNextSave = true

            viewModel.onEnabledChange(true)

            viewModel.onTimeChange(12, 15)

            viewModel.saveSettings()
        }

        val saveError = awaitState {
            !it.isBusy && it.actionError != null
        }

        assertTrue(saveError.hasChanges)
        assertTrue(saveError.canSave)
        assertFalse(repository.currentSettings.enabled)

        onMainThread {

            gateway.failNextSchedule = true

            viewModel.saveSettings()
        }

        val scheduleError = awaitState {
            !it.isBusy &&
                    it.scheduleError != null
        }

        assertTrue(repository.currentSettings.enabled)
        assertTrue(scheduleError.settings.enabled)
        assertFalse(scheduleError.hasChanges)
        assertTrue(scheduleError.canRetryScheduling)

        onMainThread {

            viewModel.retryScheduling()
        }

        val recovered = awaitState {
            !it.isBusy &&
                    it.scheduleError == null &&
                    it.nextTriggerMillis != null
        }

        assertEquals(
            "Programación actualizada correctamente.",
            recovered.successMessage
        )
    }

    private class FakeReminderRepository(
        initialSettings: ReminderSettings
    ) : ReminderRepository {

        private val settings =
            MutableStateFlow(initialSettings)

        var failNextLoad = false

        var failNextSave = false

        val currentSettings: ReminderSettings
            get() = settings.value

        override fun observeSettings():
                Flow<ReminderSettings> = flow {

            if (failNextLoad) {

                failNextLoad = false

                throw IOException(
                    "Error de lectura simulado"
                )
            }

            emitAll(settings)
        }

        override suspend fun saveSettings(
            settings: ReminderSettings
        ) {

            if (failNextSave) {

                failNextSave = false

                throw IOException(
                    "Error de guardado simulado"
                )
            }

            this.settings.value = settings
        }

        override suspend fun resetSettings() {

            settings.value =
                ReminderSettings.default()
        }
    }

    private class FakeAlarmGateway(
        var currentStatus: ReminderNotificationStatus
    ) : ReminderAlarmGateway {

        var failNextSchedule = false

        var lastAppliedSettings:
                ReminderSettings? = null

        override fun getStatus():
                ReminderNotificationStatus {

            return currentStatus
        }

        override fun applySettings(
            settings: ReminderSettings
        ): Long? {

            if (failNextSchedule) {

                failNextSchedule = false

                throw IllegalStateException(
                    "Error de programación simulado"
                )
            }

            lastAppliedSettings = settings

            return if (settings.enabled) {

                1800000000000L

            } else {

                null
            }
        }
    }
}