package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.components.ProPaywallDialog
import com.example.ui.components.RestTimerDialog
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0A0A0C")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0F0F13"))
        )
        setContent {
            ZarrinFitTheme {
                ZarrinFitApp()
            }
        }
    }
}

private data class NavItemSpec(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItemSpec(MainTab.WORKOUT, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
    NavItemSpec(MainTab.EXERCISES, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavItemSpec(MainTab.DIET, Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    NavItemSpec(MainTab.PROGRESS, Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
    NavItemSpec(MainTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun ZarrinFitApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackMessage) {
        val msg = uiState.snackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearSnack()
        }
    }

    if (!uiState.isInitialized) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ChampionshipGold)
        }
        return
    }

    // Show onboarding on first launch or when editing profile
    if (uiState.profile == null || uiState.showEditProfileWizard) {
        OnboardingScreen(
            existingProfile = uiState.profile,
            isGenerating = uiState.isGeneratingPlan,
            onCancelEdit = if (uiState.profile != null) ({ viewModel.closeEditProfileWizard() }) else null,
            onSubmit = { input -> viewModel.submitProfileAndGenerate(input) }
        )
        return
    }

    // Return to Workout tab when pressing Back on secondary tabs
    BackHandler(enabled = uiState.selectedTab != MainTab.WORKOUT) {
        viewModel.selectTab(MainTab.WORKOUT)
    }

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ElevatedCharcoal,
                    contentColor = ChampagneGold,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianDeep,
                contentColor = IvoryText,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                navItems.forEach { item ->
                    val selected = uiState.selectedTab == item.tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(item.tab) },
                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}"),
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.tab.titleFa
                            )
                        },
                        label = {
                            Text(
                                text = item.tab.titleFa,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ObsidianVoid,
                            selectedTextColor = ChampagneGold,
                            indicatorColor = ChampionshipGold,
                            unselectedIconColor = WarmMutedText,
                            unselectedTextColor = WarmMutedText
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ObsidianVoid)
        ) {
            Crossfade(
                targetState = uiState.selectedTab,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter),
                label = "main_tab_crossfade"
            ) { tab ->
                when (tab) {
                    MainTab.WORKOUT -> WorkoutScreen(
                        uiState = uiState,
                        onSelectDay = viewModel::selectWorkoutDay,
                        onOpenTimer = { sec, exName -> viewModel.showRestTimer(sec, exName) },
                        onReopenTimer = viewModel::reopenRestTimer,
                        onLogSet = viewModel::logSetDraft,
                        onRemoveSet = viewModel::removeSetDraft,
                        onFinishSession = viewModel::finishWorkoutSession,
                        onOpenPaywall = viewModel::openPaywall,
                        onRegeneratePlan = viewModel::regenerateCurrentPlan,
                        onNavigateToExercises = { viewModel.selectTab(MainTab.EXERCISES) }
                    )

                    MainTab.EXERCISES -> ExercisesScreen(
                        onQuickLogWeight = viewModel::addStandaloneWeightNote
                    )

                    MainTab.DIET -> DietScreen(
                        uiState = uiState,
                        onSelectVariant = viewModel::selectDietVariant,
                        onToggleMeal = viewModel::toggleMeal,
                        onAdjustWater = viewModel::adjustWater,
                        onOpenPaywall = viewModel::openPaywall
                    )

                    MainTab.PROGRESS -> ProgressScreen(
                        uiState = uiState,
                        onAddBodyMeasurement = viewModel::addBodyMeasurement,
                        onDeleteMeasurement = viewModel::deleteBodyMeasurement,
                        onAddWeightNote = viewModel::addStandaloneWeightNote,
                        onDeleteWeightNote = viewModel::deleteWeightNote,
                        onDeleteWorkoutLog = viewModel::deleteWorkoutLog,
                        onOpenPaywall = viewModel::openPaywall
                    )

                    MainTab.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onEditProfile = viewModel::openEditProfileWizard,
                        onRegeneratePlan = viewModel::regenerateCurrentPlan,
                        onUpdateAudio = viewModel::updateAudioSettings,
                        onTestVoice = viewModel::testVoiceAlert,
                        onOpenPaywall = viewModel::openPaywall,
                        onOpenMyket = viewModel::openMyketStore,
                        onCopiedMessage = viewModel::showSnack
                    )
                }
            }
        }
    }

    if (uiState.restTimer.isVisible) {
        RestTimerDialog(
            state = uiState.restTimer,
            voiceEnabled = uiState.audioSettings.voiceEnabled,
            onToggleVoice = {
                viewModel.updateAudioSettings { it.copy(voiceEnabled = !it.voiceEnabled) }
            },
            onStartPause = {
                if (uiState.restTimer.isRunning) {
                    viewModel.pauseRestTimer()
                } else {
                    val startSec = if (uiState.restTimer.finishedRecently || uiState.restTimer.remainingSeconds == 0) {
                        uiState.restTimer.totalSeconds
                    } else null
                    viewModel.startRestTimer(startSec)
                }
            },
            onReset = viewModel::resetRestTimer,
            onSelectPreset = { sec -> viewModel.startRestTimer(sec) },
            onAdjust = viewModel::adjustRestTimerSeconds,
            onMinimize = viewModel::minimizeRestTimer,
            onClose = viewModel::dismissRestTimer
        )
    }

    if (uiState.showPaywallSheet) {
        ProPaywallDialog(
            accessStatus = uiState.accessStatus,
            onDismiss = viewModel::closePaywall,
            onOpenMyket = viewModel::openMyketStore,
            onActivateCode = viewModel::activateProCode,
            onCopiedMessage = viewModel::showSnack
        )
    }
}
