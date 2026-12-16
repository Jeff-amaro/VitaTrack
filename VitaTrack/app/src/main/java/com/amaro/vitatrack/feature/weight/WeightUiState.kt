package com.amaro.vitatrack.feature.weight

import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.weight.WeightAnalyticsSummary

data class WeightUiState(

    val records: List<WeightRecord> = emptyList(),

    val summary: WeightAnalyticsSummary? = null,

    val isLoading: Boolean = true,

    val loadError: String? = null,

    val isFormOpen: Boolean = false,

    val editingRecord: WeightRecord? = null,

    val weightInput: String = "",

    val selectedDateMillis: Long = 0L,

    val notes: String = "",

    val isSaving: Boolean = false,

    val isDeleting: Boolean = false,

    val recordToDelete: WeightRecord? = null,

    val saveError: String? = null,

    val deleteError: String? = null,

    val successMessage: String? = null
) {

    val currentWeekRecords: List<WeightRecord>
        get() {

            val week = summary?.currentWeek
                ?: return emptyList()

            return records.filter {
                it.recordedAtMillis in
                        week.startMillis until
                        week.endMillis
            }
        }

    val formEnabled: Boolean
        get() = isFormOpen &&
                !isSaving &&
                !isDeleting

    val isEditing: Boolean
        get() = editingRecord != null

    val weightValue: Double?
        get() {

            val normalized = weightInput
                .trim()
                .replace(',', '.')

            return normalized.toDoubleOrNull()
        }

    val weightError: String?
        get() {

            if (!isFormOpen) return null

            val normalized = weightInput
                .trim()
                .replace(',', '.')

            if (normalized.isEmpty()) {

                return "Ingresa tu peso"
            }

            val value = normalized.toDoubleOrNull()

            if (value == null || !value.isFinite()) {

                return "Ingresa un peso válido"
            }

            if (value < WeightRecord.MIN_WEIGHT_KG ||
                value > WeightRecord.MAX_WEIGHT_KG
            ) {

                return "El peso debe estar entre 20 y 300 kg"
            }

            if (!WeightDateUtils.hasSingleDecimal(value)) {

                return "Usa como máximo un decimal"
            }

            return null
        }

    val notesError: String?
        get() {

            if (!isFormOpen) return null

            if (notes.length > WeightRecord.MAX_NOTES_LENGTH) {

                return "La nota no puede superar los " +
                        "${WeightRecord.MAX_NOTES_LENGTH} caracteres"
            }

            return null
        }

    val canSave: Boolean
        get() = formEnabled &&
                selectedDateMillis > 0L &&
                weightError == null &&
                notesError == null
}
