package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.repository.CalendarRepository
import com.example.ui.HavadethViewModelFactory
import com.example.ui.birthday.BirthdayScreen
import com.example.ui.birthday.BirthdayViewModel
import com.example.ui.calendar.CalendarScreen
import com.example.ui.calendar.CalendarViewModel
import com.example.ui.converter.ConverterScreen
import com.example.ui.converter.ConverterViewModel
import com.example.ui.explorer.EventsExplorerScreen
import com.example.ui.explorer.ExplorerViewModel
import com.example.ui.notes.NotesListScreen
import com.example.ui.notes.NotesViewModel
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel

object AppRoutes {
    const val CALENDAR = "calendar"
    const val BIRTHDAY = "birthday"
    const val CONVERTER = "converter"
    const val SETTINGS = "settings"
    const val EXPLORER = "events_explorer"
    const val NOTES_LIST = "notes_list"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    BottomNavItem(
        route = AppRoutes.CALENDAR,
        label = "تقویم",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth
    ),
    BottomNavItem(
        route = AppRoutes.BIRTHDAY,
        label = "تولد",
        selectedIcon = Icons.Filled.Cake,
        unselectedIcon = Icons.Outlined.Cake
    ),
    BottomNavItem(
        route = AppRoutes.CONVERTER,
        label = "تبدیل تاریخ",
        selectedIcon = Icons.Filled.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz
    ),
    BottomNavItem(
        route = AppRoutes.SETTINGS,
        label = "تنظیمات",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

@Composable
fun HavadethAppRoot(
    repository: CalendarRepository,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val factory = HavadethViewModelFactory(repository)

    val calendarViewModel: CalendarViewModel = viewModel(factory = factory)
    val explorerViewModel: ExplorerViewModel = viewModel(factory = factory)
    val birthdayViewModel: BirthdayViewModel = viewModel(factory = factory)
    val converterViewModel: ConverterViewModel = viewModel(factory = factory)
    val notesViewModel: NotesViewModel = viewModel(factory = factory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isPrimaryTab = primaryTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isPrimaryTab && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isPrimaryTab && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.CALENDAR
                    ) {
                        composable(AppRoutes.CALENDAR) {
                            CalendarScreen(
                                viewModel = calendarViewModel,
                                onOpenExplorer = { navController.navigate(AppRoutes.EXPLORER) },
                                onOpenNotesList = { navController.navigate(AppRoutes.NOTES_LIST) }
                            )
                        }
                        composable(AppRoutes.BIRTHDAY) {
                            BirthdayScreen(viewModel = birthdayViewModel)
                        }
                        composable(AppRoutes.CONVERTER) {
                            ConverterScreen(viewModel = converterViewModel)
                        }
                        composable(AppRoutes.SETTINGS) {
                            SettingsScreen(viewModel = settingsViewModel)
                        }
                        composable(AppRoutes.EXPLORER) {
                            EventsExplorerScreen(
                                viewModel = explorerViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AppRoutes.NOTES_LIST) {
                            NotesListScreen(
                                viewModel = notesViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
