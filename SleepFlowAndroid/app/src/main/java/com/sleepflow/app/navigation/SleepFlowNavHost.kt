package com.sleepflow.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sleepflow.app.di.AppContainer
import com.sleepflow.app.presentation.alarms.AlarmEditorScreen
import com.sleepflow.app.presentation.alarms.AlarmsScreen
import com.sleepflow.app.presentation.alarms.AlarmsViewModel
import com.sleepflow.app.presentation.calculator.CalculationResultsScreen
import com.sleepflow.app.presentation.calculator.CalculatorScreen
import com.sleepflow.app.presentation.calculator.CalculatorViewModel
import com.sleepflow.app.presentation.home.HomeScreen
import com.sleepflow.app.presentation.home.HomeViewModel
import com.sleepflow.app.presentation.insights.InsightsScreen
import com.sleepflow.app.presentation.insights.InsightsViewModel
import com.sleepflow.app.presentation.onboarding.OnboardingScreen
import com.sleepflow.app.presentation.settings.SettingsScreen
import com.sleepflow.app.presentation.settings.SettingsViewModel
import com.sleepflow.app.ui.components.BottomNavItem
import com.sleepflow.app.ui.components.CustomBottomNavigation
import com.sleepflow.app.ui.components.EmptyState
import com.sleepflow.app.ui.components.SleepFlowBackground
import kotlinx.coroutines.launch

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val CALCULATOR = "calculator"
    const val CALCULATION_RESULTS = "calculation_results"
    const val INSIGHTS = "insights"
    const val ALARMS = "alarms"
    const val ALARM_EDITOR = "alarm_editor"
    const val SETTINGS = "settings"
}

@Composable
fun SleepFlowNavHost(
    container: AppContainer
) {
    val hasCompletedOnboarding by container.preferencesRepository.hasCompletedOnboarding
        .collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    val completed = hasCompletedOnboarding ?: return
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(
            alarmRepository = container.alarmRepository,
            sleepPlanRepository = container.sleepPlanRepository,
            preferencesRepository = container.preferencesRepository,
            alarmScheduler = container.alarmScheduler
        )
    )
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()

    val calculatorViewModel: CalculatorViewModel = viewModel(
        factory = CalculatorViewModel.factory(
            preferencesRepository = container.preferencesRepository,
            alarmRepository = container.alarmRepository,
            sleepPlanRepository = container.sleepPlanRepository,
            alarmScheduler = container.alarmScheduler
        )
    )
    val alarmsViewModel: AlarmsViewModel = viewModel(
        factory = AlarmsViewModel.factory(
            alarmRepository = container.alarmRepository,
            preferencesRepository = container.preferencesRepository,
            alarmScheduler = container.alarmScheduler
        )
    )
    val alarmsState by alarmsViewModel.uiState.collectAsStateWithLifecycle()

    val insightsViewModel: InsightsViewModel = viewModel(
        factory = InsightsViewModel.factory(
            sleepPlanRepository = container.sleepPlanRepository,
            preferencesRepository = container.preferencesRepository
        )
    )
    val insightsState by insightsViewModel.uiState.collectAsStateWithLifecycle()

    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(
            preferencesRepository = container.preferencesRepository
        )
    )
    val settingsPrefs by settingsViewModel.preferences.collectAsStateWithLifecycle()
    val calculatorState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navItems = remember {
        listOf(
            BottomNavItem(Routes.HOME, "Home", "🌙"),
            BottomNavItem(Routes.CALCULATOR, "Calculator", "🧮"),
            BottomNavItem(Routes.INSIGHTS, "Insights", "📊"),
            BottomNavItem(Routes.ALARMS, "Alarms", "⏰"),
            BottomNavItem(Routes.SETTINGS, "Settings", "⚙️")
        )
    }

    val showBottomBar = currentRoute != null && currentRoute != Routes.ONBOARDING

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    SleepFlowBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (showBottomBar) {
                    CustomBottomNavigation(
                        items = navItems,
                        selectedId = currentRoute ?: Routes.HOME,
                        onSelect = navigateTab
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = if (completed) Routes.HOME else Routes.ONBOARDING,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onComplete = {
                            scope.launch {
                                container.preferencesRepository.setOnboardingCompleted(true)
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = homeState,
                        onPlanSleepClick = { navigateTab(Routes.CALCULATOR) },
                        onSettingsClick = { navigateTab(Routes.SETTINGS) },
                        onToggleAlarm = homeViewModel::toggleNextAlarm
                    )
                }

                composable(Routes.CALCULATOR) {
                    CalculatorScreen(
                        uiState = calculatorState,
                        onModeChange = calculatorViewModel::setMode,
                        onTimeChange = calculatorViewModel::setTime,
                        onLatencyChange = calculatorViewModel::setLatency,
                        onCycleDurationChange = calculatorViewModel::setCycleDuration,
                        onToggle24Hour = calculatorViewModel::toggle24Hour,
                        onSelectOption = calculatorViewModel::selectOption,
                        onOpenResults = {
                            navController.navigate(Routes.CALCULATION_RESULTS)
                        }
                    )
                }

                composable(Routes.CALCULATION_RESULTS) {
                    val selected = calculatorState.selectedOption
                    if (selected != null) {
                        CalculationResultsScreen(
                            option = selected,
                            use24Hour = calculatorState.use24Hour,
                            onBack = { navController.popBackStack() },
                            onSetAlarm = { option ->
                                calculatorViewModel.saveAlarmAndPlan(option) {
                                    navigateTab(Routes.ALARMS)
                                }
                            }
                        )
                    }
                }

                composable(Routes.INSIGHTS) {
                    InsightsScreen(
                        uiState = insightsState,
                        onPeriodChange = insightsViewModel::setPeriod,
                        onOpenCalculator = { navigateTab(Routes.CALCULATOR) }
                    )
                }

                composable(Routes.ALARMS) {
                    AlarmsScreen(
                        uiState = alarmsState,
                        onAddAlarm = { navController.navigate(Routes.ALARM_EDITOR) },
                        onEditAlarm = { alarm ->
                            navController.navigate("${Routes.ALARM_EDITOR}?alarmId=${alarm.id}")
                        },
                        onToggleAlarm = alarmsViewModel::toggleAlarm,
                        onDeleteAlarm = alarmsViewModel::deleteAlarm
                    )
                }

                composable("${Routes.ALARM_EDITOR}?alarmId={alarmId}") { entry ->
                    val alarmId = entry.arguments?.getString("alarmId")?.toLongOrNull()
                    val existing = alarmsState.alarms.firstOrNull { it.id == alarmId }
                    AlarmEditorScreen(
                        existingAlarm = existing,
                        use24Hour = alarmsState.use24Hour,
                        onCancel = { navController.popBackStack() },
                        onSave = { entity ->
                            alarmsViewModel.saveAlarm(entity) {
                                navController.popBackStack()
                            }
                        }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        preferences = settingsPrefs,
                        onDarkThemeChange = settingsViewModel::setDarkTheme,
                        onLatencyChange = settingsViewModel::setSleepLatency,
                        onCycleDurationChange = settingsViewModel::setCycleDuration,
                        onPreferredCyclesChange = settingsViewModel::setPreferredCycles,
                        onSoundChange = settingsViewModel::setDefaultAlarmSoundUri,
                        onSnoozeChange = settingsViewModel::setSnoozeDuration,
                        onVibrationChange = settingsViewModel::setVibrationEnabled,
                        on24HourChange = settingsViewModel::setUse24HourFormat
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceholderDestination(
    emoji: String,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        EmptyState(
            emoji = emoji,
            title = title,
            subtitle = subtitle
        )
    }
}
