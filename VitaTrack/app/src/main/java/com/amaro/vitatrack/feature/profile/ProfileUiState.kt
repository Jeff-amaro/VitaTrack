package com.amaro.vitatrack.feature.profile

import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.domain.validation.ProfileValidator

data class ProfileUiState(

    val profile: LocalProfile =
        LocalProfile.empty(),

    val draftAlias: String = "",

    val isEditing: Boolean = false,

    val isLoading: Boolean = true,

    val isSaving: Boolean = false,

    val isClearing: Boolean = false,

    val isClearConfirmationOpen: Boolean = false,

    val loadError: String? = null,

    val actionError: String? = null,

    val successMessage: String? = null

) {

    val isReady: Boolean
        get() = !isLoading &&
                loadError == null

    val isBusy: Boolean
        get() = isSaving || isClearing

    val hasError: Boolean
        get() = loadError != null

    val canRetry: Boolean
        get() = !isLoading &&
                !isBusy &&
                hasError

    val displayName: String
        get() = profile.displayName

    val hasAlias: Boolean
        get() = profile.hasAlias

    val normalizedAlias: String
        get() = ProfileValidator.normalizeAlias(
            draftAlias
        )

    val aliasError: String?
        get() = ProfileValidator.validateAlias(
            draftAlias
        )

    val aliasCharacterCount: Int
        get() = normalizedAlias.codePointCount(
            0,
            normalizedAlias.length
        )

    val maxAliasLength: Int
        get() = ProfileValidator.MAX_ALIAS_LENGTH

    val hasChanges: Boolean
        get() = normalizedAlias != profile.alias

    val canEdit: Boolean
        get() = isReady &&
                !isBusy &&
                !isEditing &&
                !isClearConfirmationOpen

    val formEnabled: Boolean
        get() = isEditing &&
                !isBusy

    val canSave: Boolean
        get() = isReady &&
                formEnabled &&
                hasChanges &&
                aliasError == null

    val canCancel: Boolean
        get() = isEditing &&
                !isBusy

    val canClear: Boolean
        get() = isReady &&
                hasAlias &&
                !isBusy &&
                !isEditing &&
                !isClearConfirmationOpen

    val canConfirmClear: Boolean
        get() = isReady &&
                hasAlias &&
                isClearConfirmationOpen &&
                !isBusy
}