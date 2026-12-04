package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.SportsMma
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.DigiviceSyncRepository
import com.example.data.local.DigiDatabase
import com.example.data.remote.DigiviceCloudRepository
import com.example.health.StepFitnessManager
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.DigidexScreen
import com.example.ui.screens.DigiviceHomeScreen
import com.example.ui.screens.EvolutionCutsceneOverlay
import com.example.ui.screens.PartnerBioScreen
import com.example.ui.screens.TamerStatsScreen
import com.example.ui.screens.WatchFaceCompanionScreen
import com.example.ui.theme.DigiVPetTheme
import com.example.ui.theme.DigiviceAmber
import com.example.ui.viewmodel.DigiviceViewModel
import com.example.widget.DigiviceGlanceWidget
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class DigiviceTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DEVICE("device", R.string.tab_device, Icons.Filled.Pets, Icons.Outlined.Pets),
    BIO("bio", R.string.tab_bio, Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    BATTLE("battle", R.string.tab_battle, Icons.Filled.SportsMma, Icons.Outlined.SportsMma),
    DIGIDEX("digidex", R.string.tab_digidex, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    TAMER("tamer", R.string.tab_tamer, Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DigiVPetTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Tamer"
        key(uid) {
            DigiviceMainShell(
                currentUserId = uid,
                displayName = displayName
            )
        }
    }
}

@Composable
fun DigiviceMainShell(
    currentUserId: String,
    displayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: DigiviceViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val cloudRepo = DigiviceCloudRepository(firestore)
                val localDao = DigiDatabase.getInstance(app).digiDao()
                val syncRepo = DigiviceSyncRepository(localDao, cloudRepo) {
                    runCatching { DigiviceGlanceWidget().updateAll(app) }
                }
                DigiviceViewModel(app, syncRepo, currentUserId, displayName)
            }
        }
    )

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = StepFitnessManager.createHealthPermissionContract()
    ) { granted ->
        viewModel.onHealthPermissionsResult(granted)
    }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onActivityPermissionResult(granted)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onNotificationPermissionResult(granted)
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.onNotificationPermissionResult(true)
        }
    }

    val triggerStepSync: () -> Unit = {
        viewModel.syncStepsAndFitness(
            requestHealthPermissions = {
                val perms = StepFitnessManager.requiredHealthPermissions()
                if (perms.isNotEmpty()) {
                    healthPermissionLauncher.launch(perms)
                }
            },
            requestActivityPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                } else {
                    viewModel.onActivityPermissionResult(true)
                }
            }
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(DigiviceTab.DEVICE) }
    var showWatchCompanion by rememberSaveable { mutableStateOf(false) }

    if (activeTab != DigiviceTab.DEVICE && !uiState.battleArena.isInBattle && !showWatchCompanion) {
        BackHandler { activeTab = DigiviceTab.DEVICE }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        DigiviceTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_${tab.route}")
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
                if (useNavRail) {
                    NavigationRail {
                        DigiviceTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = DigiviceAmber,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else if (showWatchCompanion) {
                        WatchFaceCompanionScreen(
                            uiState = uiState,
                            onSelectTheme = viewModel::setWatchFaceTheme,
                            onToggleStepRing = viewModel::toggleWatchStepRing,
                            onSyncWatchNow = viewModel::syncToWatchNow,
                            onRefreshWatches = viewModel::refreshConnectedWatches,
                            onBack = { showWatchCompanion = false }
                        )
                    } else {
                        when (activeTab) {
                            DigiviceTab.DEVICE -> DigiviceHomeScreen(
                                uiState = uiState,
                                onFeedMeal = viewModel::feedMeal,
                                onFeedProtein = viewModel::feedProtein,
                                onTrain = viewModel::trainPartner,
                                onClean = viewModel::cleanPoop,
                                onToggleSleep = viewModel::toggleSleep,
                                onHeal = viewModel::healPartner,
                                onPraise = viewModel::praisePartner,
                                onToggleLcdMode = viewModel::toggleClassicLcd,
                                onTriggerEvolution = viewModel::triggerEvolution,
                                onRenamePartner = viewModel::renamePartner,
                                onHatchNewEgg = viewModel::hatchNewEgg,
                                onSyncSteps = triggerStepSync,
                                onRequestDeviceSensor = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                    } else {
                                        viewModel.onActivityPermissionResult(true)
                                    }
                                },
                                onOpenHealthConnect = viewModel::openHealthConnectApp,
                                onOpenPartnerBio = { activeTab = DigiviceTab.BIO },
                                onOpenWatchCompanion = {
                                    viewModel.refreshConnectedWatches()
                                    showWatchCompanion = true
                                },
                                onToggleSound = viewModel::toggleSoundEffects
                            )
                            DigiviceTab.BIO -> PartnerBioScreen(
                                uiState = uiState,
                                onRetryShowBio = viewModel::refreshCurrentShowBio,
                                onTriggerEvolution = viewModel::triggerEvolution
                            )
                            DigiviceTab.BATTLE -> BattleArenaScreen(
                                uiState = uiState,
                                onStartBattle = viewModel::startBattle,
                                onCloseBattle = viewModel::closeBattleArena
                            )
                            DigiviceTab.DIGIDEX -> DigidexScreen(uiState = uiState)
                            DigiviceTab.TAMER -> TamerStatsScreen(
                                uiState = uiState,
                                onSyncNow = viewModel::syncNow,
                                onSyncSteps = triggerStepSync,
                                onOpenWatchCompanion = {
                                    viewModel.refreshConnectedWatches()
                                    showWatchCompanion = true
                                },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                },
                                onSetSoundEnabled = viewModel::setSoundEffectsEnabled,
                                onTestSound = viewModel::playTestSound,
                                onToggleNotifications = { enabled ->
                                    viewModel.setNotificationsEnabled(enabled, requestNotificationPermission)
                                },
                                onTestNotification = {
                                    viewModel.sendTestNotification(requestNotificationPermission)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.evolutionCutscene?.let { cutscene ->
        EvolutionCutsceneOverlay(
            cutscene = cutscene,
            onDismiss = viewModel::dismissEvolutionCutscene
        )
    }
}
