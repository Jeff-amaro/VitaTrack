package com.amaro.vitatrack

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.domain.repository.ProfileRepository
import com.amaro.vitatrack.feature.profile.ProfileContentScreen
import com.amaro.vitatrack.feature.profile.ProfileViewModel
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var repository:
            UiProfileRepository

    private fun openProfile(
        alias: String = "Alex"
    ) {

        repository = UiProfileRepository(
            LocalProfile.fromAlias(alias)
        )

        val factory =
            ProfileViewModel.factory(repository)

        composeRule.setContent {

            var darkMode by remember {
                mutableStateOf(false)
            }

            val profileViewModel:
                    ProfileViewModel = viewModel(
                factory = factory
            )

            val state by profileViewModel.uiState
                .collectAsStateWithLifecycle()

            VitaTrackTheme(
                darkTheme = darkMode
            ) {

                ProfileContentScreen(
                    uiState = state,
                    darkMode = darkMode,
                    onThemeChange = {
                        darkMode = it
                    },
                    onStartEditing =
                        profileViewModel::startEditing,
                    onAliasChange =
                        profileViewModel::onAliasChange,
                    onSave =
                        profileViewModel::saveProfile,
                    onCancelEditing =
                        profileViewModel::cancelEditing,
                    onRequestClear =
                        profileViewModel::requestClearProfile,
                    onConfirmClear =
                        profileViewModel::confirmClearProfile,
                    onCancelClear =
                        profileViewModel::cancelClearProfile,
                    onRetry =
                        profileViewModel::retryLoading,
                    onDismissSuccess =
                        profileViewModel::clearSuccessMessage,
                    onDismissError =
                        profileViewModel::clearActionError
                )
            }
        }

        composeRule.waitUntil(
            timeoutMillis = 10000L
        ) {

            composeRule
                .onAllNodesWithText("Editar perfil")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun clickButton(
        text: String
    ) {

        composeRule.onNode(
            hasText(text) and hasClickAction()
        ).performScrollTo()
            .performClick()
    }

    private fun waitForText(
        text: String
    ) {

        composeRule.waitUntil(
            timeoutMillis = 10000L
        ) {

            composeRule.onAllNodesWithText(text)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    @Test
    fun screen_validatesAndSavesAlias() {

        openProfile()

        clickButton("Editar perfil")

        val aliasField = composeRule.onNode(
            hasSetTextAction()
        )

        aliasField.performScrollTo()
            .performTextReplacement(
                "A".repeat(41)
            )

        composeRule.onNode(
            hasText("Guardar cambios") and
                    hasClickAction()
        ).performScrollTo()
            .assertIsNotEnabled()

        aliasField.performScrollTo()
            .performTextReplacement(
                "Alias nuevo"
            )

        clickButton("Guardar cambios")

        waitForText(
            "Perfil actualizado correctamente."
        )

        composeRule.onNodeWithText(
            "Alias nuevo"
        ).performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {

            assertEquals(
                "Alias nuevo",
                repository.currentProfile.alias
            )
        }
    }

    @Test
    fun screen_cancelsAndConfirmsAliasRemoval() {

        openProfile()

        clickButton("Eliminar alias")

        composeRule.onNode(
            hasText("Cancelar") and
                    hasClickAction()
        ).performClick()

        composeRule.onNodeWithText(
            "Alex"
        ).performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {

            assertEquals(
                "Alex",
                repository.currentProfile.alias
            )
        }

        clickButton("Eliminar alias")

        composeRule.onNode(
            hasText("Eliminar") and
                    hasClickAction()
        ).performClick()

        waitForText(
            "El alias del perfil fue eliminado."
        )

        composeRule.onNodeWithText(
            "Puedes personalizar tu perfil"
        ).performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {

            assertEquals(
                LocalProfile.empty(),
                repository.currentProfile
            )
        }
    }

    private class UiProfileRepository(
        initialProfile: LocalProfile
    ) : ProfileRepository {

        private val profile =
            MutableStateFlow(initialProfile)

        val currentProfile: LocalProfile
            get() = profile.value

        override fun observeProfile():
                Flow<LocalProfile> = profile

        override suspend fun saveProfile(
            profile: LocalProfile
        ) {

            this.profile.value = profile
        }

        override suspend fun clearProfile() {

            profile.value =
                LocalProfile.empty()
        }
    }
}