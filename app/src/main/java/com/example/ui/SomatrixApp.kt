package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.security.AppLockHelper
import com.example.ui.components.dotMatrixBackdrop
import com.example.ui.screens.InterventionsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PatternsScreen
import com.example.ui.screens.SettingsExportScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.SomatrixTheme

object SomatrixRoutes {
    const val TODAY = "today"
    const val TRIALS = "trials"
    const val PATTERNS = "patterns"
    const val SYSTEM = "system"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_TABS = listOf(
    NavTab(SomatrixRoutes.TODAY, "Today", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavTab(SomatrixRoutes.TRIALS, "Trials", Icons.Rounded.Medication, Icons.Outlined.Medication),
    NavTab(SomatrixRoutes.PATTERNS, "Patterns", Icons.Rounded.Insights, Icons.Outlined.Insights),
    NavTab(SomatrixRoutes.SYSTEM, "System", Icons.Rounded.Tune, Icons.Outlined.Tune)
)

@Composable
fun SomatrixApp(vm: SomatrixViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val prefs = state.prefs
    val snackbarHostState = remember { SnackbarHostState() }
    val ctx = LocalContext.current

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    SomatrixTheme(
        colorway = prefs.colorway,
        darkMode = prefs.darkMode,
        oledTrueBlack = prefs.oledTrueBlack,
        dyslexiaFriendly = prefs.brainFogDyslexiaMode,
        reducedMotion = prefs.reducedMotion,
        hapticsEnabled = prefs.hapticsEnabled,
        oneHandedMode = prefs.oneHandedMode
    ) {
        when {
            prefs.appLockEnabled && !state.isUnlocked -> {
                LockGateScreen(
                    onUnlockClick = {
                        val activity = ctx as? FragmentActivity
                        if (activity != null && AppLockHelper.canAuthenticate(activity)) {
                            AppLockHelper.authenticate(
                                activity = activity,
                                onSuccess = { vm.unlockApp() },
                                onError = { vm.notifyMessage(it) }
                            )
                        } else {
                            vm.unlockApp()
                        }
                    }
                )
            }
            !prefs.onboardingCompleted -> {
                Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    OnboardingScreen(state = state, vm = vm)
                }
            }
            else -> {
                MainNavigationShell(state = state, vm = vm, snackbarHostState = snackbarHostState)
            }
        }
    }
}

@Composable
private fun LockGateScreen(onUnlockClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .dotMatrixBackdrop()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = cs.primary, modifier = Modifier.size(44.dp))
            com.example.ui.components.SomatrixBrandTitle(yourColor = cs.primary, somatrixColor = cs.onBackground)
            Text("Journal locked for privacy", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onUnlockClick, modifier = Modifier.testTag("unlock_app_btn")) {
                Text("Unlock with Biometrics / PIN")
            }
        }
    }
}

@Composable
private fun MainNavigationShell(
    state: SomatrixUiState,
    vm: SomatrixViewModel,
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: SomatrixRoutes.TODAY
    val dueCount = state.dueForWeeklyCheckIn.size

    var prefillTrialName by remember { mutableStateOf<String?>(null) }
    var prefillTrialSymptoms by remember { mutableStateOf<String?>(null) }

    val navigateTab: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(SomatrixRoutes.TODAY) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                                    if (tab.route == SomatrixRoutes.TRIALS && dueCount > 0) {
                                        BadgedBox(badge = { Badge { Text("$dueCount") } }) {
                                            Icon(icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                                    if (tab.route == SomatrixRoutes.TRIALS && dueCount > 0) {
                                        BadgedBox(badge = { Badge { Text("$dueCount") } }) {
                                            Icon(icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = SomatrixRoutes.TODAY,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(SomatrixRoutes.TODAY) {
                        TodayScreen(
                            state = state,
                            vm = vm,
                            onJumpToTrials = { navigateTab(SomatrixRoutes.TRIALS) },
                            onJumpToBackup = { navigateTab(SomatrixRoutes.SYSTEM) }
                        )
                    }
                    composable(SomatrixRoutes.TRIALS) {
                        InterventionsScreen(
                            state = state,
                            vm = vm,
                            prefillTrialName = prefillTrialName,
                            prefillTrialSymptoms = prefillTrialSymptoms,
                            onPrefillConsumed = {
                                prefillTrialName = null
                                prefillTrialSymptoms = null
                            }
                        )
                    }
                    composable(SomatrixRoutes.PATTERNS) {
                        PatternsScreen(
                            state = state,
                            onStartTrialFromEvidence = { name, syms ->
                                prefillTrialName = name
                                prefillTrialSymptoms = syms
                                navigateTab(SomatrixRoutes.TRIALS)
                            },
                            onShareBibliography = { dump ->
                                vm.shareTextFile("somatrix_annotated_bibliography.txt", "text/plain", dump)
                            }
                        )
                    }
                    composable(SomatrixRoutes.SYSTEM) {
                        SettingsExportScreen(state = state, vm = vm)
                    }
                }
            }
        }
    }
}
