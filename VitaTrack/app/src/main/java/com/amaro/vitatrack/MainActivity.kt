package com.amaro.vitatrack

import android.content.pm.ApplicationInfo
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amaro.vitatrack.core.designsystem.ThemeViewModel
import com.amaro.vitatrack.core.navigation.VitaNavigationBar
import com.amaro.vitatrack.core.navigation.VitaNavHost
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Verificacion temporal en desarrollo
        if ((applicationInfo.flags and
                    ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            initializeDatabase()
        }

        setContent {

            val themeViewModel: ThemeViewModel = viewModel()

            val darkMode by themeViewModel.darkMode
                .collectAsStateWithLifecycle()

            val themeError by themeViewModel.error
                .collectAsStateWithLifecycle()

            SideEffect {
                val controller =
                    WindowCompat.getInsetsController(
                        window,
                        window.decorView
                    )

                controller.isAppearanceLightStatusBars =
                    !darkMode

                controller.isAppearanceLightNavigationBars =
                    !darkMode
            }

            VitaTrackTheme(
                darkTheme = darkMode
            ) {

                val navController =
                    rememberNavController()

                val navBackStackEntry by navController
                    .currentBackStackEntryAsState()

                val currentRoute =
                    navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor =
                        MaterialTheme.colorScheme.background,
                    bottomBar = {

                        VitaNavigationBar(
                            currentRoute = currentRoute,
                            onDestinationClick = { destination ->

                                if (currentRoute != destination.route) {

                                    navController.navigate(
                                        destination.route
                                    ) {

                                        popUpTo(
                                            navController.graph
                                                .findStartDestination().id
                                        ) {
                                            saveState = true
                                        }

                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                ) { innerPadding ->

                    VitaNavHost(
                        navController = navController,
                        darkMode = darkMode,
                        onThemeChange =
                            themeViewModel::setDarkMode,
                        themeError = themeError,
                        modifier =
                            Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun initializeDatabase() {

        lifecycleScope.launch {

            try {
                val database =
                    VitaTrackDatabase.getInstance(
                        applicationContext
                    )

                database.activityDao()
                    .observeAll()
                    .first()

                Log.d(
                    "VitaTrackDB",
                    "Base de datos inicializada correctamente"
                )

            } catch (exception: SQLiteException) {

                Log.e(
                    "VitaTrackDB",
                    "Error al inicializar la base de datos",
                    exception
                )
            }
        }
    }
}