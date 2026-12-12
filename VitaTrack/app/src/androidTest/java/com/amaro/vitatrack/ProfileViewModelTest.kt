package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.domain.repository.ProfileRepository
import com.amaro.vitatrack.feature.profile.ProfileUiState
import com.amaro.vitatrack.feature.profile.ProfileViewModel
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
class ProfileViewModelTest {

    private val store = ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore: ViewModelStore
                get() = store
        }

    private lateinit var repository:
            FakeProfileRepository

    private lateinit var viewModel:
            ProfileViewModel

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
        initialAlias: String = "",
        failLoading: Boolean = false
    ) {

        onMainThread {

            repository =
                FakeProfileRepository(
                    LocalProfile.fromAlias(initialAlias)
                )

            repository.failNextLoad =
                failLoading

            viewModel =
                ViewModelProvider(
                    owner,
                    ProfileViewModel.factory(repository)
                )[ProfileViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (ProfileUiState) -> Boolean
    ): ProfileUiState {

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
    fun viewModel_loadsAndSavesNormalizedAlias() {

        createViewModel()

        val initial = awaitState {
            it.isReady
        }

        assertFalse(initial.hasAlias)

        onMainThread {

            viewModel.startEditing()

            viewModel.onAliasChange(
                "  Alex  "
            )
        }

        assertTrue(
            viewModel.uiState.value.canSave
        )

        onMainThread {

            viewModel.saveProfile()
        }

        val saved = awaitState {
            !it.isBusy &&
                    !it.isEditing &&
                    it.profile.alias == "Alex" &&
                    it.successMessage != null
        }

        assertEquals(
            "Alex",
            saved.displayName
        )

        assertEquals(
            "Alex",
            repository.currentProfile.alias
        )
    }

    @Test
    fun viewModel_rejectsInvalidAliasAndCancelsChanges() {

        createViewModel(
            initialAlias = "Alex"
        )

        awaitState {
            it.isReady
        }

        onMainThread {

            viewModel.startEditing()

            viewModel.onAliasChange(
                "A".repeat(41)
            )

            viewModel.saveProfile()
        }

        val invalid = viewModel.uiState.value

        assertTrue(invalid.isEditing)
        assertNotNull(invalid.aliasError)
        assertFalse(invalid.canSave)

        assertEquals(
            "Alex",
            repository.currentProfile.alias
        )

        onMainThread {

            viewModel.cancelEditing()
        }

        val canceled = viewModel.uiState.value

        assertFalse(canceled.isEditing)

        assertEquals(
            "Alex",
            canceled.draftAlias
        )
    }

    @Test
    fun viewModel_preservesDraftAfterSaveError() {

        createViewModel(
            initialAlias = "Alex"
        )

        awaitState {
            it.isReady
        }

        onMainThread {

            repository.failNextSave = true

            viewModel.startEditing()
            viewModel.onAliasChange("María")
            viewModel.saveProfile()
        }

        val error = awaitState {
            it.actionError != null &&
                    !it.isBusy
        }

        assertTrue(error.isEditing)
        assertEquals("María", error.draftAlias)
        assertEquals("Alex", error.profile.alias)
        assertTrue(error.canSave)

        onMainThread {

            viewModel.saveProfile()
        }

        val recovered = awaitState {
            !it.isBusy &&
                    !it.isEditing &&
                    it.profile.alias == "María" &&
                    it.successMessage != null
        }

        assertNull(recovered.actionError)

        assertEquals(
            "María",
            repository.currentProfile.alias
        )
    }

    @Test
    fun viewModel_requiresConfirmationBeforeClearing() {

        createViewModel(
            initialAlias = "Alex"
        )

        awaitState {
            it.isReady
        }

        onMainThread {

            // Sin confirmación no debe eliminar.

            viewModel.confirmClearProfile()

            viewModel.requestClearProfile()
        }

        assertTrue(
            viewModel.uiState.value
                .isClearConfirmationOpen
        )

        assertEquals(
            "Alex",
            repository.currentProfile.alias
        )

        onMainThread {

            viewModel.cancelClearProfile()
        }

        assertFalse(
            viewModel.uiState.value
                .isClearConfirmationOpen
        )

        assertTrue(
            viewModel.uiState.value.hasAlias
        )

        onMainThread {

            viewModel.requestClearProfile()

            viewModel.confirmClearProfile()
        }

        val cleared = awaitState {
            !it.isBusy &&
                    !it.hasAlias &&
                    it.successMessage != null
        }

        assertEquals(
            "Perfil local",
            cleared.displayName
        )

        assertEquals(
            LocalProfile.empty(),
            repository.currentProfile
        )
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        createViewModel(
            initialAlias = "Alex",
            failLoading = true
        )

        val error = awaitState {
            it.hasError
        }

        assertTrue(error.canRetry)
        assertFalse(error.canEdit)

        onMainThread {

            viewModel.retryLoading()
        }

        val recovered = awaitState {
            it.isReady
        }

        assertFalse(recovered.hasError)

        assertEquals(
            "Alex",
            recovered.profile.alias
        )
    }

    @Test
    fun viewModel_recoversFromClearError() {

        createViewModel(
            initialAlias = "Alex"
        )

        awaitState {
            it.isReady
        }

        onMainThread {

            repository.failNextClear = true

            viewModel.requestClearProfile()

            viewModel.confirmClearProfile()
        }

        val error = awaitState {
            !it.isBusy &&
                    it.actionError != null
        }

        assertTrue(error.hasAlias)
        assertTrue(error.canClear)

        assertEquals(
            "Alex",
            repository.currentProfile.alias
        )

        onMainThread {

            viewModel.requestClearProfile()

            viewModel.confirmClearProfile()
        }

        val recovered = awaitState {
            !it.isBusy &&
                    !it.hasAlias &&
                    it.successMessage != null
        }

        assertNull(recovered.actionError)
        assertFalse(recovered.canClear)
    }

    private class FakeProfileRepository(
        initialProfile: LocalProfile
    ) : ProfileRepository {

        private val profile =
            MutableStateFlow(initialProfile)

        var failNextLoad = false

        var failNextSave = false

        var failNextClear = false

        val currentProfile: LocalProfile
            get() = profile.value

        override fun observeProfile():
                Flow<LocalProfile> = flow {

            if (failNextLoad) {

                failNextLoad = false

                throw IOException(
                    "Error de lectura simulado"
                )
            }

            emitAll(profile)
        }

        override suspend fun saveProfile(
            profile: LocalProfile
        ) {

            if (failNextSave) {

                failNextSave = false

                throw IOException(
                    "Error de guardado simulado"
                )
            }

            this.profile.value = profile
        }

        override suspend fun clearProfile() {

            if (failNextClear) {

                failNextClear = false

                throw IOException(
                    "Error de eliminación simulado"
                )
            }

            profile.value =
                LocalProfile.empty()
        }
    }
}