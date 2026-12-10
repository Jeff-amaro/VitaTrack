package com.amaro.vitatrack

import com.amaro.vitatrack.core.navigation.VitaDestination
import com.amaro.vitatrack.feature.home.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class VitaTrackUnitTest {

    @Test
    fun homeViewModel_hasCorrectInitialState() {
        val viewModel = HomeViewModel()
        val state = viewModel.uiState.value

        assertEquals("VitaTrack", state.title)
        assertEquals("Tu bienestar, a tu ritmo", state.subtitle)
        assertFalse(state.isLoading)
    }

    @Test
    fun navigation_hasFiveMainDestinations() {
        assertEquals(
            5,
            VitaDestination.entries.size
        )

        assertEquals(
            listOf(
                "home",
                "training",
                "records",
                "analytics",
                "profile"
            ),
            VitaDestination.entries.map { it.route }
        )
    }

    @Test
    fun navigation_routesAreUnique() {
        val routes = VitaDestination.entries.map {
            it.route
        }

        assertEquals(
            routes.size,
            routes.distinct().size
        )
    }
}