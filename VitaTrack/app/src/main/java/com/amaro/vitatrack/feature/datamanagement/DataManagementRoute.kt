package com.amaro.vitatrack.feature.datamanagement

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.ActivityRepositoryImpl
import com.amaro.vitatrack.data.repository.DataManagementRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.ExportRepositoryImpl
import com.amaro.vitatrack.data.repository.RoutineRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.data.repository.WeightRepositoryImpl
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl
import java.io.IOException

@Composable
fun DataManagementRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    val appContext = context.applicationContext

    val factory = remember(appContext) {

        val database =
            VitaTrackDatabase.getInstance(appContext)

        val exerciseRepository =
            ExerciseRepositoryImpl()

        val exportRepository = ExportRepositoryImpl(
            activityRepository =
                ActivityRepositoryImpl(
                    database.activityDao()
                ),
            sessionRepository =
                SessionRepositoryImpl(
                    database.sessionDao(),
                    exerciseRepository
                ),
            wellbeingRepository =
                WellbeingRepositoryImpl(
                    database.wellbeingDao()
                ),
            weightRepository =
                WeightRepositoryImpl(
                    database.weightRecordDao()
                ),
            routineRepository =
                RoutineRepositoryImpl(
                    database.routineDao(),
                    exerciseRepository
                )
        )

        val managementRepository =
            DataManagementRepositoryImpl(database)

        DataManagementViewModel.factory(
            exportRepository = exportRepository,
            managementRepository = managementRepository
        )
    }

    val dataViewModel: DataManagementViewModel =
        viewModel(factory = factory)

    val uiState by dataViewModel.uiState
        .collectAsStateWithLifecycle()

    var isDocumentPickerOpen by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(dataViewModel) {

        dataViewModel.refreshInventory()
    }

    LaunchedEffect(uiState.pendingDocument) {

        if (uiState.pendingDocument == null) {
            isDocumentPickerOpen = false
        }
    }

    val documentLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.StartActivityForResult()
        ) { result ->

            isDocumentPickerOpen = false

            val uri =
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.data
                } else {
                    null
                }

            if (uri != null) {

                val resolver =
                    appContext.contentResolver

                dataViewModel.saveExport { document ->

                    val output =
                        resolver.openOutputStream(
                            uri,
                            "w"
                        ) ?: throw IOException(
                            "No se pudo abrir el archivo"
                        )

                    document.writeTo(output)
                }

            } else {

                dataViewModel.cancelExport()
            }
        }

    val handleBack: () -> Unit = {

        if (uiState.canNavigateBack &&
            !isDocumentPickerOpen
        ) {

            when {

                uiState.isDeleteConfirmationOpen -> {
                    dataViewModel.cancelDeletion()
                }

                uiState.isAwaitingDestination -> {
                    dataViewModel.cancelExport()
                }

                else -> {
                    onBack()
                }
            }
        }
    }

    BackHandler(
        enabled = true,
        onBack = handleBack
    )

    DataManagementScreen(
        uiState = uiState,

        onFormatChange =
            dataViewModel::onFormatChange,

        onExportCategoryToggle =
            dataViewModel::onExportCategoryToggle,

        onIncludeNotesChange =
            dataViewModel::onIncludeNotesChange,

        onSelectAllExport =
            dataViewModel::selectAllExportCategories,

        onClearExport =
            dataViewModel::clearExportCategories,

        onPrepareExport =
            dataViewModel::prepareExport,

        onSaveDocument = {

            val document =
                uiState.pendingDocument

            if (document != null &&
                uiState.canSaveDocument &&
                !isDocumentPickerOpen
            ) {

                val intent =
                    Intent(
                        Intent.ACTION_CREATE_DOCUMENT
                    ).apply {

                        addCategory(
                            Intent.CATEGORY_OPENABLE
                        )

                        type = document.mimeType

                        putExtra(
                            Intent.EXTRA_TITLE,
                            document.fileName
                        )
                    }

                isDocumentPickerOpen = true

                try {

                    documentLauncher.launch(intent)

                } catch (_: Exception) {

                    isDocumentPickerOpen = false

                    Toast.makeText(
                        context,
                        "No se pudo abrir el selector de archivos.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        },

        onCancelExport = {

            if (!isDocumentPickerOpen) {
                dataViewModel.cancelExport()
            }
        },

        onDeletionCategoryToggle =
            dataViewModel::onDeletionCategoryToggle,

        onClearDeletion =
            dataViewModel::clearDeletionCategories,

        onRequestDeletion =
            dataViewModel::requestDeletion,

        onConfirmDeletion =
            dataViewModel::confirmDeletion,

        onCancelDeletion =
            dataViewModel::cancelDeletion,

        onRefresh =
            dataViewModel::refreshInventory,

        onRetry =
            dataViewModel::retryLoading,

        onDismissSuccess =
            dataViewModel::clearSuccessMessage,

        onDismissError =
            dataViewModel::clearActionError,

        onBack = handleBack,

        modifier = modifier
    )
}