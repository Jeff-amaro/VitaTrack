package com.amaro.vitatrack.domain.validation

import com.amaro.vitatrack.domain.model.ExportCategory

object ExportValidator {

    const val MIN_CATEGORIES = 1

    fun validateCategories(
        categories: Set<ExportCategory>
    ): String? {

        return if (
            categories.size < MIN_CATEGORIES
        ) {

            "Selecciona al menos una categoría para exportar"

        } else {

            null
        }
    }

    fun isValid(
        categories: Set<ExportCategory>
    ): Boolean {

        return validateCategories(
            categories
        ) == null
    }
}