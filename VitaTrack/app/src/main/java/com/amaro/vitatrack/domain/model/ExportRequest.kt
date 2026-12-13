package com.amaro.vitatrack.domain.model

import com.amaro.vitatrack.domain.validation.ExportValidator

data class ExportRequest(

    val format: ExportFormat =
        ExportFormat.CSV,

    val categories: Set<ExportCategory> =
        emptySet(),

    val includeNotes: Boolean = false

) {

    val selectedCount: Int
        get() = categories.size

    val hasSelectedCategories: Boolean
        get() = categories.isNotEmpty()

    val validationError: String?
        get() = ExportValidator
            .validateCategories(categories)

    val isValid: Boolean
        get() = validationError == null

    val allCategoriesSelected: Boolean
        get() = categories.containsAll(
            ExportCategory.entries
        )

    fun isSelected(
        category: ExportCategory
    ): Boolean {

        return category in categories
    }

    fun toggleCategory(
        category: ExportCategory
    ): ExportRequest {

        val updatedCategories =
            if (isSelected(category)) {

                categories - category

            } else {

                categories + category
            }

        return copy(
            categories = updatedCategories
        )
    }

    fun selectAll(): ExportRequest {

        return copy(
            categories =
                ExportCategory.entries.toSet()
        )
    }

    fun clearCategories(): ExportRequest {

        return copy(
            categories = emptySet()
        )
    }

    fun withFormat(
        format: ExportFormat
    ): ExportRequest {

        return copy(
            format = format
        )
    }

    fun withNotes(
        includeNotes: Boolean
    ): ExportRequest {

        return copy(
            includeNotes = includeNotes
        )
    }

    companion object {

        fun default(): ExportRequest {

            return ExportRequest()
        }
    }
}