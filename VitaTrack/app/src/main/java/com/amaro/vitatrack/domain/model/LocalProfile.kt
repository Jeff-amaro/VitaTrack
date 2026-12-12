package com.amaro.vitatrack.domain.model

import com.amaro.vitatrack.domain.validation.ProfileValidator

data class LocalProfile(

    val alias: String = ""

) {

    init {

        require(
            ProfileValidator.isValid(alias)
        ) {

            "El alias del perfil no es válido"
        }

        require(
            alias ==
                    ProfileValidator.normalizeAlias(alias)
        ) {

            "El alias debe estar normalizado"
        }
    }

    val hasAlias: Boolean
        get() = alias.isNotBlank()

    val displayName: String
        get() = alias.ifBlank {

            "Perfil local"
        }

    companion object {

        fun empty(): LocalProfile {

            return LocalProfile()
        }

        fun fromAlias(
            alias: String
        ): LocalProfile {

            require(
                ProfileValidator.isValid(alias)
            ) {

                "El alias del perfil no es válido"
            }

            return LocalProfile(

                alias =
                    ProfileValidator.normalizeAlias(
                        alias
                    )
            )
        }
    }
}