package com.ranchcode.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ranchcode.app.ui.habits.HabitsScreen
import com.ranchcode.app.ui.journal.JournalScreen
import com.ranchcode.app.ui.onboarding.OnboardingScreen
import com.ranchcode.app.ui.settings.SettingsScreen
import com.ranchcode.app.ui.stats.StatsScreen
import com.ranchcode.app.ui.today.TodayScreen

private enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    TODAY("today", "Aujourd'hui", Icons.Filled.WbTwilight),
    HABITS("habits", "Le Code", Icons.Filled.Gavel),
    JOURNAL("journal", "Bilan", Icons.Filled.EditNote),
    STATS("stats", "Suivi", Icons.Filled.BarChart),
    SETTINGS("settings", "Reglages", Icons.Filled.Settings)
}

@Composable
fun RanchNavHost(appViewModel: AppViewModel = viewModel(factory = RanchViewModelFactory)) {
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val current = settings

    when {
        current == null -> Box(Modifier.fillMaxSize())
        !current.onboardingDone -> OnboardingScreen(onDone = appViewModel::finishOnboarding)
        else -> MainScaffold()
    }
}

@Composable
private fun MainScaffold() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Destination.entries.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == destination.route
                    } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(destination.icon, contentDescription = destination.label)
                        },
                        label = {
                            Text(
                                text = destination.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.TODAY.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Destination.TODAY.route) { TodayScreen(contentPadding = innerPadding) }
            composable(Destination.HABITS.route) { HabitsScreen(contentPadding = innerPadding) }
            composable(Destination.JOURNAL.route) { JournalScreen(contentPadding = innerPadding) }
            composable(Destination.STATS.route) { StatsScreen(contentPadding = innerPadding) }
            composable(Destination.SETTINGS.route) { SettingsScreen(contentPadding = innerPadding) }
        }
    }
}
