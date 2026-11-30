package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.catalog.GuidedJourneysCatalog
import com.example.ui.PranayamaViewModel
import com.example.ui.SessionStatus
import com.example.ui.components.SessionCompleteSheet
import com.example.ui.components.VoiceSettingsSheet
import com.example.ui.screens.BreatheScreen
import com.example.ui.screens.GuidedPlayerScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.JourneysScreen
import com.example.ui.theme.PranaFlowTheme

const val ROUTE_BREATHE = "breathe"
const val ROUTE_JOURNEYS = "journeys"
const val ROUTE_JOURNAL = "journal"
const val ROUTE_GUIDED_PLAYER = "guided_player"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TOP_DESTINATIONS = listOf(
    TopLevelDestination(
        route = ROUTE_BREATHE,
        labelRes = R.string.nav_breathe,
        selectedIcon = Icons.Rounded.SelfImprovement,
        unselectedIcon = Icons.Outlined.SelfImprovement,
        testTag = "nav_breathe_item",
    ),
    TopLevelDestination(
        route = ROUTE_JOURNEYS,
        labelRes = R.string.nav_journeys,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_journeys_item",
    ),
    TopLevelDestination(
        route = ROUTE_JOURNAL,
        labelRes = R.string.nav_journal,
        selectedIcon = Icons.Rounded.Book,
        unselectedIcon = Icons.Outlined.Book,
        testTag = "nav_journal_item",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PranaFlowTheme {
                PranaFlowApp(
                    onKeepScreenOnChanged = { keepOn ->
                        if (keepOn) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PranaFlowApp(
    viewModel: PranayamaViewModel = viewModel(),
    onKeepScreenOnChanged: (Boolean) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_BREATHE
    val haptics = LocalHapticFeedback.current
    var showVoiceSettings by remember { mutableStateOf(false) }

    // Keep screen awake during active breathing or preparation
    val keepScreenOn = uiState.status == SessionStatus.Running ||
        uiState.status == SessionStatus.Preparing
    DisposableEffect(keepScreenOn) {
        onKeepScreenOnChanged(keepScreenOn)
        onDispose {
            onKeepScreenOnChanged(false)
        }
    }

    // Trigger subtle haptic feedback on phase transitions
    LaunchedEffect(uiState.hapticPulseToken) {
        if (uiState.hapticPulseToken > 0L && uiState.settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val isInGuidedPlayer = currentRoute == ROUTE_GUIDED_PLAYER

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavRail && !isInGuidedPlayer) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail && !isInGuidedPlayer) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_BREATHE,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(ROUTE_BREATHE) {
                        BreatheScreen(
                            uiState = uiState,
                            onSelectPreset = viewModel::selectPreset,
                            onSelectRounds = viewModel::selectRounds,
                            onSaveCustomPreset = viewModel::saveCustomPreset,
                            onDeleteCustomPreset = viewModel::deleteCustomPreset,
                            onToggleChimes = viewModel::toggleChimes,
                            onToggleVoice = viewModel::toggleVoice,
                            onToggleHaptics = viewModel::toggleHaptics,
                            onOpenVoiceSettings = { showVoiceSettings = true },
                            onBegin = viewModel::startTimerPractice,
                            onPause = viewModel::pauseSession,
                            onResume = viewModel::resumeSession,
                            onEnd = viewModel::endSessionEarly,
                        )
                    }

                    composable(ROUTE_JOURNEYS) {
                        JourneysScreen(
                            journeys = uiState.journeys,
                            onStartJourney = { journey ->
                                viewModel.startGuidedJourney(journey)
                                navController.navigate(ROUTE_GUIDED_PLAYER)
                            },
                        )
                    }

                    composable(ROUTE_JOURNAL) {
                        JournalScreen(
                            uiState = uiState,
                            onRepeatSession = { session ->
                                val journey = viewModel.findJourneyForSession(session)
                                if (journey != null) {
                                    viewModel.startGuidedJourney(journey)
                                    navController.navigate(ROUTE_GUIDED_PLAYER)
                                } else {
                                    viewModel.applyPresetFromSession(session)
                                    navController.navigate(ROUTE_BREATHE) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onDeleteSession = viewModel::deleteSession,
                        )
                    }

                    composable(ROUTE_GUIDED_PLAYER) {
                        val activeJourney = uiState.activeJourney
                            ?: GuidedJourneysCatalog.journeys.first()
                        GuidedPlayerScreen(
                            journey = activeJourney,
                            uiState = uiState,
                            onToggleChimes = viewModel::toggleChimes,
                            onToggleVoice = viewModel::toggleVoice,
                            onToggleHaptics = viewModel::toggleHaptics,
                            onOpenVoiceSettings = { showVoiceSettings = true },
                            onPause = viewModel::pauseSession,
                            onResume = viewModel::resumeSession,
                            onEnd = {
                                val hadRounds = uiState.currentRound > 1 &&
                                    uiState.status != SessionStatus.Preparing
                                viewModel.endSessionEarly()
                                if (!hadRounds) {
                                    navController.popBackStack()
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    val completedStatus = uiState.status as? SessionStatus.Completed
    if (completedStatus != null) {
        SessionCompleteSheet(
            summary = completedStatus.summary,
            onSave = { mood ->
                viewModel.saveCompletedSession(mood)
                if (isInGuidedPlayer) {
                    navController.popBackStack()
                }
            },
            onDiscard = {
                viewModel.dismissCompletedSession()
                if (isInGuidedPlayer) {
                    navController.popBackStack()
                }
            },
        )
    }

    if (showVoiceSettings) {
        VoiceSettingsSheet(
            settings = uiState.settings,
            availableVoices = uiState.availableVoices,
            onSelectVoice = viewModel::setSelectedVoice,
            onSetSpeechRate = viewModel::setVoiceSpeechRate,
            onSetPitch = viewModel::setVoicePitch,
            onSetSoothingCadence = viewModel::setVoiceSoothingCadence,
            onPreviewVoice = viewModel::previewCurrentVoice,
            onDismiss = { showVoiceSettings = false },
        )
    }
}
