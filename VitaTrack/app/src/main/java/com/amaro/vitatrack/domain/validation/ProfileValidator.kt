package com.amaro.vitatrack.domain.validation

object ProfileValidator {

    const val MAX_ALIAS_LENGTH = 40

    fun normalizeAlias(
        alias: String
    ): String {

        return alias.trim()
    }

    fun validateAlias(
        alias: String
    ): String? {

        val normalized =
            normalizeAlias(alias)

        return when {

            alias.any {
                Character.isISOControl(it.code)
            } -> {

                "El alias contiene caracteres no permitidos"
            }

            normalized.codePointCount(
                0,
                normalized.length
            ) > MAX_ALIAS_LENGTH -> {

                "El alias no puede superar los 40 caracteres"
            }

            else -> null
        }
    }

    fun isValid(
        alias: String
    ): Boolean {

        return validateAlias(alias) == null
    }
}