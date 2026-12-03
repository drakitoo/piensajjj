package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AdaptiveNavigationRail
import com.example.ui.components.AppRoutes
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.screens.InicioScreen
import com.example.ui.screens.ProgresoScreen
import com.example.ui.screens.PruebaScreen
import com.example.ui.theme.ReaccionVitalTheme
import com.example.ui.viewmodel.ReactionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReaccionVitalTheme {
                ReaccionVitalApp()
            }
        }
    }
}

@Composable
fun ReaccionVitalApp(
    viewModel: ReactionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.INICIO

    val navigateToTab: (String) -> Unit = { route ->
        val activeRoute = navController.currentBackStackEntry?.destination?.route
        if (activeRoute != route) {
            if (route == AppRoutes.INICIO) {
                val popped = navController.popBackStack(AppRoutes.INICIO, inclusive = false)
                if (!popped) {
                    navController.navigate(AppRoutes.INICIO) {
                        launchSingleTop = true
                    }
                }
            } else {
                navController.navigate(route) {
                    popUpTo(AppRoutes.INICIO) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val bottomPadding = if (useRail) 28.dp else 116.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                AdaptiveNavigationRail(
                    currentRoute = currentRoute,
                    onNavigate = navigateToTab
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.INICIO,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(AppRoutes.INICIO) {
                        InicioScreen(
                            uiState = uiState,
                            onToggleEsp = viewModel::toggleEspConnection,
                            onStartTestClick = { navigateToTab(AppRoutes.PRUEBA) },
                            onSeeMoreProgressClick = { navigateToTab(AppRoutes.PROGRESO) },
                            bottomContentPadding = bottomPadding
                        )
                    }
                    composable(AppRoutes.PRUEBA) {
                        PruebaScreen(
                            uiState = uiState,
                            onToggleEsp = viewModel::toggleEspConnection,
                            onSelectLevel = viewModel::selectLevel,
                            onStartTest = viewModel::startTest,
                            onManualTap = viewModel::registerManualTap,
                            onFinishTest = viewModel::finishTest,
                            onRepeatTest = viewModel::resetTestSetup,
                            onViewProgress = { navigateToTab(AppRoutes.PROGRESO) },
                            bottomContentPadding = bottomPadding
                        )
                    }
                    composable(AppRoutes.PROGRESO) {
                        ProgresoScreen(
                            uiState = uiState,
                            onSelectPeriod = viewModel::setProgressPeriod,
                            bottomContentPadding = bottomPadding
                        )
                    }
                }

                if (!useRail) {
                    FloatingBottomNavBar(
                        currentRoute = currentRoute,
                        onNavigate = navigateToTab,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 600.dp)
                    )
                }
            }
        }
    }
}
