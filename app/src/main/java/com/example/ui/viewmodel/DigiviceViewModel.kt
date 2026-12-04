package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.DigiviceSoundEffect
import com.example.audio.DigiviceSoundEngine
import com.example.data.DigiviceSyncRepository
import com.example.data.local.LocalBattleLog
import com.example.data.local.LocalDigidexUnlock
import com.example.data.local.LocalPartner
import com.example.data.local.LocalPlayerStats
import com.example.data.local.LocalStepFitness
import com.example.data.remote.DigimonShowBioRepository
import com.example.data.remote.ShowBioProfile
import com.example.health.HealthConnectAvailability
import com.example.health.StepFitnessManager
import com.example.health.StepSyncDiagnostic
import com.example.model.BattleEngine
import com.example.model.BattleSimulationResult
import com.example.model.DigimonCatalog
import com.example.model.DigimonSpecies
import com.example.model.DigimonStage
import com.example.model.EvolutionMilestone
import com.example.model.SpriteAnimationState
import com.example.model.TamerRank
import com.example.notifications.DigiviceAlertType
import com.example.notifications.DigiviceNotificationManager
import com.example.wear.ConnectedWatchNode
import com.example.wear.PhoneWearDataSync
import com.example.wear.PhoneWearListenerService
import com.example.wear.WearWatchFaceTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class BattleArenaState(
    val isInBattle: Boolean = false,
    val opponent: DigimonSpecies? = null,
    val simulation: BattleSimulationResult? = null,
    val currentTurnIndex: Int = -1,
    val playerHp: Int = 100,
    val opponentHp: Int = 100,
    val playerAnim: SpriteAnimationState = SpriteAnimationState.IDLE,
    val opponentAnim: SpriteAnimationState = SpriteAnimationState.IDLE,
    val latestTurnText: String = "",
    val isFinished: Boolean = false
)

data class EvolutionCutsceneState(
    val fromSpecies: DigimonSpecies,
    val toSpecies: DigimonSpecies,
    val phaseText: String,
    val completed: Boolean
)

data class DigiviceUiState(
    val isLoading: Boolean = true,
    val partner: LocalPartner? = null,
    val stats: LocalPlayerStats? = null,
    val battleLogs: List<LocalBattleLog> = emptyList(),
    val unlocks: Map<String, LocalDigidexUnlock> = emptyMap(),
    val readyEvolutions: List<EvolutionMilestone> = emptyList(),
    val stepFitness: LocalStepFitness? = null,
    val stepDiagnostic: StepSyncDiagnostic? = null,
    val isSyncingSteps: Boolean = false,
    val currentShowBio: ShowBioProfile? = null,
    val isLoadingShowBio: Boolean = false,
    val connectedWatches: List<ConnectedWatchNode> = emptyList(),
    val watchFaceTheme: WearWatchFaceTheme = WearWatchFaceTheme.OLIVE_LCD,
    val showStepRingOnWatch: Boolean = true,
    val isSyncingWatch: Boolean = false,
    val watchSyncStatus: String? = null,
    val spriteAnim: SpriteAnimationState = SpriteAnimationState.IDLE,
    val classicLcdMode: Boolean = true,
    val statusBanner: String? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val battleArena: BattleArenaState = BattleArenaState(),
    val evolutionCutscene: EvolutionCutsceneState? = null,
    val soundEffectsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val notificationPermissionGranted: Boolean = false
)

class DigiviceViewModel(
    private val appContext: Context,
    private val syncRepository: DigiviceSyncRepository,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val showBioRepository: DigimonShowBioRepository = DigimonShowBioRepository(),
    private val soundEngine: DigiviceSoundEngine = DigiviceSoundEngine(appContext),
    private val notificationManager: DigiviceNotificationManager = DigiviceNotificationManager(appContext)
) : ViewModel() {

    private val watchPrefs by lazy {
        appContext.getSharedPreferences(PhoneWearListenerService.PREFS_WATCH_COMPANION, Context.MODE_PRIVATE)
    }

    private val _spriteAnim = MutableStateFlow(SpriteAnimationState.IDLE)
    private val _classicLcdMode = MutableStateFlow(true)
    private val _statusBanner = MutableStateFlow<String?>(null)
    private val _isSyncing = MutableStateFlow(false)
    private val _syncMessage = MutableStateFlow<String?>(null)
    private val _battleArena = MutableStateFlow(BattleArenaState())
    private val _evolutionCutscene = MutableStateFlow<EvolutionCutsceneState?>(null)
    private val _stepDiagnostic = MutableStateFlow<StepSyncDiagnostic?>(null)
    private val _isSyncingSteps = MutableStateFlow(false)
    private val _currentShowBio = MutableStateFlow<ShowBioProfile?>(null)
    private val _isLoadingShowBio = MutableStateFlow(false)
    private val _connectedWatches = MutableStateFlow<List<ConnectedWatchNode>>(emptyList())
    private val _watchFaceTheme = MutableStateFlow(
        WearWatchFaceTheme.fromId(
            watchPrefs.getString(PhoneWearListenerService.KEY_WATCH_THEME, WearWatchFaceTheme.OLIVE_LCD.id)
        )
    )
    private val _showStepRingOnWatch = MutableStateFlow(
        watchPrefs.getBoolean(PhoneWearListenerService.KEY_WATCH_SHOW_RING, true)
    )
    private val _isSyncingWatch = MutableStateFlow(false)
    private val _watchSyncStatus = MutableStateFlow<String?>(null)
    private val _soundEffectsEnabled = MutableStateFlow(soundEngine.isSoundEnabled())
    private val _notificationPermissionGranted = MutableStateFlow(notificationManager.hasSystemNotificationPermission())
    private val _notificationsEnabled = MutableStateFlow(
        notificationManager.isNotificationsEnabledPref() && notificationManager.hasSystemNotificationPermission()
    )

    private val transientControls = combine(
        _spriteAnim,
        _classicLcdMode,
        _statusBanner,
        _isSyncing,
        _syncMessage
    ) { anim, lcd, banner, syncing, syncMsg ->
        TransientUi(anim, lcd, banner, syncing, syncMsg)
    }

    private val stepMetaControls = combine(
        syncRepository.observeStepFitness(currentUserId),
        _stepDiagnostic,
        _isSyncingSteps,
        _currentShowBio,
        _isLoadingShowBio
    ) { stepFitness, diagnostic, syncingSteps, showBio, loadingShowBio ->
        StepMetaUi(stepFitness, diagnostic, syncingSteps, showBio, loadingShowBio)
    }

    private val watchMetaControls = combine(
        _connectedWatches,
        _watchFaceTheme,
        _showStepRingOnWatch,
        _isSyncingWatch,
        _watchSyncStatus
    ) { watches, theme, showRing, syncingWatch, syncStatus ->
        WatchMetaUi(watches, theme, showRing, syncingWatch, syncStatus)
    }

    private val alertPrefsControls = combine(
        _soundEffectsEnabled,
        _notificationsEnabled,
        _notificationPermissionGranted
    ) { soundOn, notifOn, permGranted ->
        AlertPrefsUi(soundOn, notifOn, permGranted)
    }

    val uiState: StateFlow<DigiviceUiState> = combine(
        syncRepository.observeActivePartner(currentUserId),
        syncRepository.observePlayerStats(currentUserId),
        syncRepository.observeBattleLogs(currentUserId),
        syncRepository.observeDigidexUnlocks(currentUserId),
        transientControls,
        _battleArena,
        _evolutionCutscene,
        stepMetaControls,
        watchMetaControls,
        alertPrefsControls
    ) { values ->
        val partner = values[0] as LocalPartner?
        val stats = values[1] as LocalPlayerStats?
        @Suppress("UNCHECKED_CAST")
        val battles = values[2] as List<LocalBattleLog>
        @Suppress("UNCHECKED_CAST")
        val unlocksList = values[3] as List<LocalDigidexUnlock>
        val transient = values[4] as TransientUi
        val battle = values[5] as BattleArenaState
        val evo = values[6] as EvolutionCutsceneState?
        val stepMeta = values[7] as StepMetaUi
        val watchMeta = values[8] as WatchMetaUi
        val alertPrefs = values[9] as AlertPrefsUi

        val readyEvos = if (partner != null) DigimonCatalog.readyEvolutions(partner) else emptyList()
        val effectiveAnim = when {
            evo != null -> SpriteAnimationState.EVOLVING
            transient.anim != SpriteAnimationState.IDLE -> transient.anim
            partner?.sleeping == true -> SpriteAnimationState.SLEEPING
            partner?.sick == true -> SpriteAnimationState.SICK
            else -> SpriteAnimationState.IDLE
        }

        DigiviceUiState(
            isLoading = partner == null || stats == null,
            partner = partner,
            stats = stats,
            battleLogs = battles,
            unlocks = unlocksList.associateBy { it.speciesId },
            readyEvolutions = readyEvos,
            stepFitness = stepMeta.stepFitness,
            stepDiagnostic = stepMeta.diagnostic,
            isSyncingSteps = stepMeta.syncingSteps,
            currentShowBio = stepMeta.showBio,
            isLoadingShowBio = stepMeta.loadingShowBio,
            connectedWatches = watchMeta.watches,
            watchFaceTheme = watchMeta.theme,
            showStepRingOnWatch = watchMeta.showRing,
            isSyncingWatch = watchMeta.syncingWatch,
            watchSyncStatus = watchMeta.syncStatus,
            spriteAnim = effectiveAnim,
            classicLcdMode = transient.lcd,
            statusBanner = transient.banner,
            isSyncing = transient.syncing,
            syncMessage = transient.syncMsg,
            battleArena = battle,
            evolutionCutscene = evo,
            soundEffectsEnabled = alertPrefs.soundEffectsEnabled,
            notificationsEnabled = alertPrefs.notificationsEnabled,
            notificationPermissionGranted = alertPrefs.notificationPermissionGranted
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DigiviceUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = syncRepository.bootstrapAndSync(currentUserId, initialDisplayName)
            _isSyncing.value = false
            _syncMessage.value = if (res.isSuccess) "Synced with Cloud" else "Offline Mode (Local DB)"
            refreshStepDiagnostic()
            syncStepsSilently()
            refreshConnectedWatches()
        }
        viewModelScope.launch {
            syncRepository.observeActivePartner(currentUserId)
                .map { it?.speciesId }
                .distinctUntilChanged()
                .collect { speciesId ->
                    if (!speciesId.isNullOrBlank()) {
                        loadShowBioFor(speciesId, forceRefresh = false)
                    }
                }
        }
        viewModelScope.launch {
            combine(
                syncRepository.observeActivePartner(currentUserId),
                syncRepository.observeStepFitness(currentUserId),
                _watchFaceTheme,
                _showStepRingOnWatch
            ) { partner, stepFitness, theme, showRing ->
                if (partner != null) {
                    QuadPartnerSync(partner, stepFitness, theme, showRing)
                } else null
            }
                .distinctUntilChanged()
                .collect { payload ->
                    if (payload != null) {
                        PhoneWearDataSync.pushPartnerStateToWatch(
                            context = appContext,
                            partner = payload.partner,
                            stepFitness = payload.stepFitness,
                            theme = payload.theme,
                            showStepRing = payload.showRing
                        )
                    }
                }
        }
        if (_notificationsEnabled.value) {
            notificationManager.schedulePeriodicCareCheckIn()
        }
        viewModelScope.launch {
            var initialized = false
            var lastReadyIds = emptySet<String>()
            syncRepository.observeActivePartner(currentUserId)
                .collect { partner ->
                    if (partner == null) return@collect
                    val currentReady = DigimonCatalog.readyEvolutions(partner).map { it.targetSpeciesId }.toSet()
                    if (!initialized) {
                        initialized = true
                        lastReadyIds = currentReady
                    } else {
                        val newlyReady = currentReady - lastReadyIds
                        if (newlyReady.isNotEmpty()) {
                            val targetName = DigimonCatalog.getById(newlyReady.first()).name
                            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
                            notificationManager.notifyIfEligible(
                                type = DigiviceAlertType.EVOLUTION_READY,
                                title = "${partner.nickname} Can Digivolve!",
                                body = "Milestones reached for $targetName. Open your Digivice to trigger Digivolution!"
                            )
                        }
                        lastReadyIds = currentReady
                    }
                }
        }
        startVitalsTicker()
    }

    private fun startVitalsTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(20_000L)
                val partner = uiState.value.partner ?: continue
                val stats = uiState.value.stats ?: continue
                if (uiState.value.battleArena.isInBattle || uiState.value.evolutionCutscene != null) continue

                val now = System.currentTimeMillis()
                val updatedPartner = if (partner.sleeping) {
                    partner.copy(
                        energy = (partner.energy + 14).coerceAtMost(100),
                        hunger = (partner.hunger - 1).coerceAtLeast(0),
                        updatedAtMillis = now
                    )
                } else {
                    val newHunger = (partner.hunger - 3).coerceAtLeast(0)
                    val newHappy = (partner.happiness - 2).coerceAtLeast(0)
                    val newPoop = if (partner.mealsFed > 0 && partner.poopCount < 4 && (now % 3L == 0L)) {
                        partner.poopCount + 1
                    } else partner.poopCount
                    val newHygiene = (partner.hygiene - newPoop * 3).coerceAtLeast(0)
                    val becameSick = partner.sick || (newHygiene <= 15 && newHunger <= 15)
                    val addedMistake = if (newHunger == 0 || newHygiene == 0) 1 else 0
                    partner.copy(
                        hunger = newHunger,
                        happiness = newHappy,
                        hygiene = newHygiene,
                        poopCount = newPoop,
                        sick = becameSick,
                        careMistakes = (partner.careMistakes + addedMistake).coerceAtMost(1000),
                        energy = (partner.energy + 3).coerceAtMost(100),
                        updatedAtMillis = now
                    )
                }
                syncRepository.saveLocalAndSync(
                    partner = updatedPartner,
                    stats = stats,
                    pushCloudNow = false
                )

                if (updatedPartner.sick && !partner.sick) {
                    soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
                    notificationManager.notifyIfEligible(
                        type = DigiviceAlertType.SICK,
                        title = "${updatedPartner.nickname} Needs Medicine!",
                        body = "Your Digimon fell sick. Open DigiVPet to administer a Vaccine."
                    )
                } else if (!updatedPartner.sleeping && updatedPartner.hunger <= 20) {
                    notificationManager.notifyIfEligible(
                        type = DigiviceAlertType.HUNGRY,
                        title = "${updatedPartner.nickname} is Hungry!",
                        body = "Hunger is down to ${updatedPartner.hunger}%. Feed Digi-Meat soon!"
                    )
                } else if (updatedPartner.poopCount >= 2 || updatedPartner.hygiene <= 25) {
                    notificationManager.notifyIfEligible(
                        type = DigiviceAlertType.HYGIENE,
                        title = "Flush Digivice Screen!",
                        body = "${updatedPartner.nickname} has ${updatedPartner.poopCount} poop on screen. Clean up to keep hygiene high."
                    )
                }
            }
        }
    }

    private fun playTransientAnim(anim: SpriteAnimationState, banner: String, durationMs: Long = 1600L) {
        viewModelScope.launch {
            _spriteAnim.value = anim
            _statusBanner.value = banner
            delay(durationMs)
            if (_spriteAnim.value == anim) {
                _spriteAnim.value = SpriteAnimationState.IDLE
            }
            if (_statusBanner.value == banner) {
                _statusBanner.value = null
            }
        }
    }

    private fun showBriefBanner(message: String, durationMs: Long = 1800L) {
        viewModelScope.launch {
            _statusBanner.value = message
            delay(durationMs)
            if (_statusBanner.value == message) {
                _statusBanner.value = null
            }
        }
    }

    fun toggleClassicLcd() {
        soundEngine.play(DigiviceSoundEffect.BUTTON_BEEP)
        _classicLcdMode.value = !_classicLcdMode.value
    }

    fun toggleSoundEffects() {
        setSoundEffectsEnabled(!_soundEffectsEnabled.value)
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        soundEngine.setSoundEnabled(enabled)
        _soundEffectsEnabled.value = enabled
        showBriefBanner(if (enabled) "8-Bit Digivice Sounds ON" else "Digivice Sounds Muted")
    }

    fun playTestSound() {
        soundEngine.play(DigiviceSoundEffect.EVOLVE_COMPLETE, force = true)
        showBriefBanner("Played 8-bit Digivice chime!")
    }

    fun setNotificationsEnabled(enabled: Boolean, requestPermission: () -> Unit) {
        if (!enabled) {
            notificationManager.setNotificationsEnabledPref(false)
            _notificationsEnabled.value = false
            soundEngine.play(DigiviceSoundEffect.BUTTON_BEEP)
            showBriefBanner("Care & Evolution alerts paused")
            return
        }
        if (!notificationManager.hasSystemNotificationPermission()) {
            requestPermission()
            return
        }
        notificationManager.setNotificationsEnabledPref(true)
        _notificationPermissionGranted.value = true
        _notificationsEnabled.value = true
        soundEngine.play(DigiviceSoundEffect.PRAISE)
        showBriefBanner("Care & Evolution alerts enabled!")
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        _notificationPermissionGranted.value = granted
        if (granted) {
            notificationManager.setNotificationsEnabledPref(true)
            _notificationsEnabled.value = true
            soundEngine.play(DigiviceSoundEffect.PRAISE)
            showBriefBanner("Care & Evolution alerts enabled!")
        } else {
            notificationManager.setNotificationsEnabledPref(false)
            _notificationsEnabled.value = false
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            showBriefBanner("Notification permission declined. Enable in Settings anytime.", 2400L)
        }
    }

    fun sendTestNotification(requestPermission: () -> Unit) {
        if (!notificationManager.hasSystemNotificationPermission()) {
            requestPermission()
            return
        }
        if (!notificationManager.isNotificationsEnabledPref()) {
            notificationManager.setNotificationsEnabledPref(true)
            _notificationsEnabled.value = true
        }
        _notificationPermissionGranted.value = true
        val partnerName = uiState.value.partner?.nickname ?: "Digivice"
        val sent = notificationManager.notifyIfEligible(
            type = DigiviceAlertType.TEST_ALERT,
            title = "$partnerName: Digital Link Ready!",
            body = "Care calls, evolution alerts, and fitness notifications are active.",
            bypassCooldown = true
        )
        soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
        showBriefBanner(
            if (sent) "Test notification sent!" else "Enable notifications in Android Settings to preview alerts.",
            2200L
        )
    }

    fun syncNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = syncRepository.syncAllToCloud(currentUserId)
            _isSyncing.value = false
            _syncMessage.value = if (res.isSuccess) {
                "Cloud Sync Complete"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Cloud Sync Failed"
            }
        }
    }

    fun refreshCurrentShowBio() {
        val speciesId = uiState.value.partner?.speciesId ?: return
        viewModelScope.launch {
            loadShowBioFor(speciesId, forceRefresh = true)
        }
    }

    private suspend fun loadShowBioFor(speciesId: String, forceRefresh: Boolean) {
        if (forceRefresh) {
            showBioRepository.clearCacheFor(speciesId)
        }
        _isLoadingShowBio.value = true
        val species = DigimonCatalog.getById(speciesId)
        val profile = showBioRepository.fetchShowProfile(species)
        if (uiState.value.partner?.speciesId == speciesId || _currentShowBio.value == null) {
            _currentShowBio.value = profile
        }
        _isLoadingShowBio.value = false
    }

    fun refreshStepDiagnostic() {
        viewModelScope.launch {
            _stepDiagnostic.value = StepFitnessManager.inspectEnvironment(appContext)
        }
    }

    fun refreshConnectedWatches() {
        viewModelScope.launch {
            _connectedWatches.value = PhoneWearDataSync.fetchConnectedWatches(appContext)
        }
    }

    fun setWatchFaceTheme(theme: WearWatchFaceTheme) {
        _watchFaceTheme.value = theme
        watchPrefs.edit().putString(PhoneWearListenerService.KEY_WATCH_THEME, theme.id).apply()
    }

    fun toggleWatchStepRing() {
        val next = !_showStepRingOnWatch.value
        _showStepRingOnWatch.value = next
        watchPrefs.edit().putBoolean(PhoneWearListenerService.KEY_WATCH_SHOW_RING, next).apply()
    }

    fun syncToWatchNow() {
        val partner = uiState.value.partner ?: return
        val stepFitness = uiState.value.stepFitness
        viewModelScope.launch {
            _isSyncingWatch.value = true
            val nodes = PhoneWearDataSync.fetchConnectedWatches(appContext)
            _connectedWatches.value = nodes
            val res = PhoneWearDataSync.pushPartnerStateToWatch(
                context = appContext,
                partner = partner,
                stepFitness = stepFitness,
                theme = _watchFaceTheme.value,
                showStepRing = _showStepRingOnWatch.value
            )
            _isSyncingWatch.value = false
            _watchSyncStatus.value = if (res.isSuccess) {
                val count = res.getOrDefault(0)
                if (count > 0) {
                    "Synced ${partner.nickname} to $count Wear OS watch(es)"
                } else {
                    "Watch face data queued — pair a Wear OS watch to receive automatically"
                }
            } else {
                "Wear Data Layer unavailable on this device"
            }
        }
    }

    fun syncStepsAndFitness(
        requestHealthPermissions: () -> Unit,
        requestActivityPermission: () -> Unit
    ) {
        viewModelScope.launch {
            val diag = StepFitnessManager.inspectEnvironment(appContext)
            _stepDiagnostic.value = diag

            if (diag.availability == HealthConnectAvailability.AVAILABLE && !diag.healthPermissionGranted) {
                requestHealthPermissions()
                return@launch
            }
            if (diag.availability != HealthConnectAvailability.AVAILABLE &&
                diag.hasHardwareStepSensor &&
                !diag.activityRecognitionGranted
            ) {
                requestActivityPermission()
                return@launch
            }
            if (diag.availability == HealthConnectAvailability.UPDATE_REQUIRED && !diag.hasHardwareStepSensor) {
                StepFitnessManager.openHealthConnectInstallOrSettings(appContext)
                return@launch
            }

            performStepReadAndApply(showBanner = true)
        }
    }

    fun onHealthPermissionsResult(granted: Set<String>) {
        viewModelScope.launch {
            val diag = StepFitnessManager.inspectEnvironment(appContext)
            _stepDiagnostic.value = diag
            if (granted.containsAll(StepFitnessManager.requiredHealthPermissions()) || diag.healthPermissionGranted) {
                performStepReadAndApply(showBanner = true)
            } else {
                _statusBanner.value = "Health Connect permission declined. You can use Device Step Sensor instead."
                delay(2400L)
                _statusBanner.value = null
            }
        }
    }

    fun onActivityPermissionResult(granted: Boolean) {
        viewModelScope.launch {
            _stepDiagnostic.value = StepFitnessManager.inspectEnvironment(appContext)
            if (granted) {
                performStepReadAndApply(showBanner = true)
            } else {
                _statusBanner.value = "Physical activity permission is needed for device step counting."
                delay(2200L)
                _statusBanner.value = null
            }
        }
    }

    fun openHealthConnectApp() {
        StepFitnessManager.openHealthConnectInstallOrSettings(appContext)
    }

    private suspend fun syncStepsSilently() {
        val diag = StepFitnessManager.inspectEnvironment(appContext)
        _stepDiagnostic.value = diag
        val canReadSilently = diag.healthPermissionGranted ||
            (diag.hasHardwareStepSensor && diag.activityRecognitionGranted)
        if (canReadSilently) {
            performStepReadAndApply(showBanner = false)
        }
    }

    private suspend fun performStepReadAndApply(showBanner: Boolean) {
        if (_isSyncingSteps.value) return
        _isSyncingSteps.value = true
        try {
            val now = System.currentTimeMillis()
            val todayKey = StepFitnessManager.todayDateKey(now)
            val existing = syncRepository.getStepFitnessOnce(currentUserId)
            val prevTodaySteps = if (existing?.todayDateKey == todayKey) existing.todaySteps else 0L
            val prevAppliedSteps = if (existing?.todayDateKey == todayKey) existing.lastAppliedSteps else 0L
            val prevLifetime = existing?.totalLifetimeSteps ?: 0L
            val dailyGoal = existing?.dailyGoalSteps ?: StepFitnessManager.DEFAULT_DAILY_GOAL_STEPS

            val outcome = StepFitnessManager.readBestTodaySteps(
                context = appContext,
                existingSensorBaselineDayKey = existing?.sensorBaselineDayKey ?: "",
                existingSensorDayStartTotal = existing?.sensorDayStartTotal ?: -1L,
                existingTodaySteps = prevTodaySteps
            )

            val newTodaySteps = maxOf(prevTodaySteps, outcome.todaySteps)
            val deltaSteps = (newTodaySteps - prevAppliedSteps).coerceAtLeast(0L)
            val newLifetimeSteps = prevLifetime + deltaSteps
            val fitnessScore = StepFitnessManager.computeFitnessScore(
                todaySteps = newTodaySteps,
                dailyGoalSteps = dailyGoal
            )

            val nextSensorBaselineKey = if (outcome.rawSensorTotal != null) todayKey else (existing?.sensorBaselineDayKey ?: "")
            val nextSensorStart = if (outcome.rawSensorTotal != null) {
                if (existing?.sensorBaselineDayKey == todayKey && existing.sensorDayStartTotal in 0L..outcome.rawSensorTotal) {
                    existing.sensorDayStartTotal
                } else {
                    outcome.rawSensorTotal
                }
            } else {
                existing?.sensorDayStartTotal ?: -1L
            }

            val updatedStepEntity = LocalStepFitness(
                userId = currentUserId,
                todayDateKey = todayKey,
                todaySteps = newTodaySteps,
                lastAppliedSteps = maxOf(prevAppliedSteps, newTodaySteps),
                totalLifetimeSteps = newLifetimeSteps,
                dailyGoalSteps = dailyGoal,
                fitnessScore = fitnessScore,
                sensorBaselineDayKey = nextSensorBaselineKey,
                sensorDayStartTotal = nextSensorStart,
                stepSource = outcome.sourceLabel,
                lastStepSyncMillis = now
            )
            syncRepository.saveStepFitness(updatedStepEntity)

            // Convert newly synced step milestones into Digimon fitness & training gains
            val crossed100 = ((newTodaySteps / 100L) - (prevAppliedSteps / 100L)).toInt().coerceAtLeast(0)
            val crossed250 = ((newTodaySteps / 250L) - (prevAppliedSteps / 250L)).toInt().coerceAtLeast(0)
            val crossed1000 = ((newTodaySteps / 1000L) - (prevAppliedSteps / 1000L)).toInt().coerceAtLeast(0)

            val partner = uiState.value.partner
            val stats = uiState.value.stats
            if (partner != null && stats != null && (crossed100 > 0 || crossed250 > 0 || crossed1000 > 0)) {
                val xpGain = crossed100 * 6
                val agiGain = crossed250 * 1
                val defGain = crossed250 * 1
                val strGain = crossed1000 * 2
                val trainGain = crossed1000
                val happyGain = crossed100 * 1
                val energyGain = crossed1000 * 5

                val leveled = applyXp(partner, xpGain)
                val updatedPartner = leveled.copy(
                    agility = leveled.agility + agiGain,
                    defense = leveled.defense + defGain,
                    strength = leveled.strength + strGain,
                    trainingCount = leveled.trainingCount + trainGain,
                    happiness = (leveled.happiness + happyGain).coerceAtMost(100),
                    energy = (leveled.energy + energyGain).coerceAtMost(100),
                    updatedAtMillis = now
                )
                val updatedStats = stats.copy(
                    totalTrainings = stats.totalTrainings + trainGain,
                    updatedAtMillis = now
                )
                val unlock = syncRepository.unlockOrUpdateSpecies(
                    userId = currentUserId,
                    speciesId = updatedPartner.speciesId,
                    level = updatedPartner.level,
                    incrementTimes = false
                )
                syncRepository.saveLocalAndSync(updatedPartner, updatedStats, unlockUpdate = unlock)

                if (showBanner) {
                    soundEngine.play(DigiviceSoundEffect.STEP_SYNC)
                    val summaryParts = buildList {
                        if (xpGain > 0) add("+$xpGain XP")
                        if (agiGain > 0) add("+$agiGain AGI/DEF")
                        if (strGain > 0) add("+$strGain STR")
                    }.joinToString(" ")
                    playTransientAnim(
                        SpriteAnimationState.TRAINING,
                        "Fit Sync: $newTodaySteps steps ($fitnessScore% FIT) • $summaryParts",
                        durationMs = 2400L
                    )
                }
            } else if (showBanner) {
                soundEngine.play(DigiviceSoundEffect.STEP_SYNC)
                playTransientAnim(
                    SpriteAnimationState.HAPPY,
                    "Steps Synced: $newTodaySteps today ($fitnessScore% Fitness)",
                    durationMs = 2000L
                )
            }
            if (fitnessScore >= 100) {
                val pName = partner?.nickname ?: "Your partner"
                notificationManager.notifyIfEligible(
                    type = DigiviceAlertType.FITNESS_GOAL,
                    title = "Daily Step Goal Reached!",
                    body = "$pName reached 100% Fitness with $newTodaySteps steps today!"
                )
            }
        } finally {
            _isSyncingSteps.value = false
        }
    }

    fun feedMeal() {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        if (partner.sleeping) {
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            playTransientAnim(SpriteAnimationState.SLEEPING, "${partner.nickname} is sleeping! Wake up first.")
            return
        }
        soundEngine.play(DigiviceSoundEffect.FEED)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val leveled = applyXp(partner, 15)
            val updated = leveled.copy(
                hunger = (leveled.hunger + 24).coerceAtMost(100),
                happiness = (leveled.happiness + 8).coerceAtMost(100),
                mealsFed = leveled.mealsFed + 1,
                strength = leveled.strength + 1,
                updatedAtMillis = now
            )
            val updatedStats = stats.copy(
                totalMealsFed = stats.totalMealsFed + 1,
                updatedAtMillis = now
            )
            val unlock = syncRepository.unlockOrUpdateSpecies(currentUserId, updated.speciesId, updated.level, false)
            syncRepository.saveLocalAndSync(updated, updatedStats, unlockUpdate = unlock)
            playTransientAnim(SpriteAnimationState.EATING, "Fed Digi-Meat! +24 Hunger, +15 XP")
        }
    }

    fun feedProtein() {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        if (partner.sleeping) {
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            playTransientAnim(SpriteAnimationState.SLEEPING, "${partner.nickname} is sleeping!")
            return
        }
        soundEngine.play(DigiviceSoundEffect.FEED)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val leveled = applyXp(partner, 10)
            val updated = leveled.copy(
                energy = (leveled.energy + 22).coerceAtMost(100),
                happiness = (leveled.happiness + 14).coerceAtMost(100),
                mealsFed = leveled.mealsFed + 1,
                agility = leveled.agility + 1,
                updatedAtMillis = now
            )
            val updatedStats = stats.copy(
                totalMealsFed = stats.totalMealsFed + 1,
                updatedAtMillis = now
            )
            syncRepository.saveLocalAndSync(updated, updatedStats)
            playTransientAnim(SpriteAnimationState.HAPPY, "Protein Shake! +22 Energy, +14 Happy")
        }
    }

    fun trainPartner() {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        if (partner.sleeping) {
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            playTransientAnim(SpriteAnimationState.SLEEPING, "Cannot train while sleeping!")
            return
        }
        if (partner.sick) {
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            playTransientAnim(SpriteAnimationState.SICK, "Heal ${partner.nickname} before training!")
            return
        }
        if (partner.energy < 15) {
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            playTransientAnim(SpriteAnimationState.IDLE, "Low Energy! Sleep or feed Protein.")
            return
        }
        soundEngine.play(DigiviceSoundEffect.TRAIN)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val leveled = applyXp(partner, 26)
            val updated = leveled.copy(
                energy = (leveled.energy - 16).coerceAtLeast(0),
                hunger = (leveled.hunger - 6).coerceAtLeast(0),
                discipline = (leveled.discipline + 6).coerceAtMost(100),
                strength = leveled.strength + 3,
                agility = leveled.agility + 2,
                defense = leveled.defense + 2,
                trainingCount = leveled.trainingCount + 1,
                updatedAtMillis = now
            )
            val updatedStats = stats.copy(
                totalTrainings = stats.totalTrainings + 1,
                updatedAtMillis = now
            )
            val unlock = syncRepository.unlockOrUpdateSpecies(currentUserId, updated.speciesId, updated.level, false)
            syncRepository.saveLocalAndSync(updated, updatedStats, unlockUpdate = unlock)
            playTransientAnim(SpriteAnimationState.TRAINING, "Training Drill! +3 STR +2 AGI +2 DEF (+26 XP)")
        }
    }

    fun cleanPoop() {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        soundEngine.play(DigiviceSoundEffect.CLEAN)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = partner.copy(
                poopCount = 0,
                hygiene = 100,
                happiness = (partner.happiness + 10).coerceAtMost(100),
                updatedAtMillis = now
            )
            syncRepository.saveLocalAndSync(updated, stats)
            playTransientAnim(SpriteAnimationState.HAPPY, "Screen Flushed Clean! Hygiene 100%")
        }
    }

    fun toggleSleep() {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        soundEngine.play(DigiviceSoundEffect.SLEEP_TOGGLE)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val nextSleep = !partner.sleeping
            val updated = partner.copy(
                sleeping = nextSleep,
                energy = if (!nextSleep) (partner.energy + 10).coerceAtMost(100) else partner.energy,
                updatedAtMillis = now
            )
            syncRepository.saveLocalAndSync(updated, stats)
            _statusBanner.value = if (nextSleep) "Lights Off: Resting..." else "Good Morning! Ready for Action"
            delay(1500L)
            _statusBanner.value = null
        }
    }

    fun healPartner() {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        soundEngine.play(DigiviceSoundEffect.HEAL)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = partner.copy(
                sick = false,
                energy = (partner.energy + 20).coerceAtMost(100),
                happiness = (partner.happiness + 10).coerceAtMost(100),
                updatedAtMillis = now
            )
            syncRepository.saveLocalAndSync(updated, stats)
            playTransientAnim(SpriteAnimationState.HAPPY, "Vaccine Administered! Restored health.")
        }
    }

    fun praisePartner() {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        if (partner.sleeping) return
        soundEngine.play(DigiviceSoundEffect.PRAISE)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val leveled = applyXp(partner, 8)
            val updated = leveled.copy(
                discipline = (leveled.discipline + 10).coerceAtMost(100),
                happiness = (leveled.happiness + 12).coerceAtMost(100),
                updatedAtMillis = now
            )
            syncRepository.saveLocalAndSync(updated, stats)
            playTransientAnim(SpriteAnimationState.HAPPY, "Praised ${partner.nickname}! +10 Discipline")
        }
    }

    fun renamePartner(newNickname: String) {
        val trimmed = newNickname.trim().take(30)
        if (trimmed.isBlank()) return
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        viewModelScope.launch {
            val updated = partner.copy(nickname = trimmed, updatedAtMillis = System.currentTimeMillis())
            syncRepository.saveLocalAndSync(updated, stats)
            _statusBanner.value = "Renamed to $trimmed"
            delay(1400L)
            _statusBanner.value = null
        }
    }

    fun triggerEvolution(milestone: EvolutionMilestone) {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        val fromSpecies = DigimonCatalog.getById(partner.speciesId)
        val toSpecies = DigimonCatalog.getById(milestone.targetSpeciesId)

        viewModelScope.launch {
            soundEngine.play(DigiviceSoundEffect.EVOLVE_START)
            _evolutionCutscene.value = EvolutionCutsceneState(
                fromSpecies = fromSpecies,
                toSpecies = toSpecies,
                phaseText = "${fromSpecies.name.uppercase()} DIGIVOLVE TO...",
                completed = false
            )
            delay(1400L)
            soundEngine.play(DigiviceSoundEffect.EVOLVE_COMPLETE)
            _evolutionCutscene.value = EvolutionCutsceneState(
                fromSpecies = toSpecies,
                toSpecies = toSpecies,
                phaseText = "${toSpecies.name.uppercase()}!!",
                completed = true
            )
            notificationManager.notifyIfEligible(
                type = DigiviceAlertType.EVOLUTION_COMPLETE,
                title = "Digivolution Complete!",
                body = "${fromSpecies.name} digivolved into ${toSpecies.name} (${toSpecies.stage.label})!",
                bypassCooldown = true
            )

            val now = System.currentTimeMillis()
            val stageBonus = (toSpecies.stage.order - fromSpecies.stage.order).coerceAtLeast(1)
            val nextNick = if (partner.nickname.equals(fromSpecies.name, ignoreCase = true)) {
                toSpecies.name
            } else partner.nickname

            val evolvedPartner = partner.copy(
                speciesId = toSpecies.id,
                nickname = nextNick,
                stage = toSpecies.stage.name,
                strength = maxOf(partner.strength + 14 * stageBonus, toSpecies.baseStrength),
                agility = maxOf(partner.agility + 12 * stageBonus, toSpecies.baseAgility),
                defense = maxOf(partner.defense + 12 * stageBonus, toSpecies.baseDefense),
                happiness = 100,
                energy = 100,
                evolutionsCount = partner.evolutionsCount + 1,
                updatedAtMillis = now
            )
            val unlock = syncRepository.unlockOrUpdateSpecies(currentUserId, toSpecies.id, evolvedPartner.level, true)
            val unlockedCount = syncRepository.getUnlockedCount(currentUserId)
            val newEvolutionsTotal = stats.totalEvolutions + 1
            val newRank = TamerRank.compute(stats.totalWins, newEvolutionsTotal, unlockedCount)
            val updatedStats = stats.copy(
                totalEvolutions = newEvolutionsTotal,
                unlockedSpeciesCount = unlockedCount,
                tamerRank = newRank.name,
                updatedAtMillis = now
            )
            syncRepository.saveLocalAndSync(evolvedPartner, updatedStats, unlockUpdate = unlock)
        }
    }

    fun dismissEvolutionCutscene() {
        _evolutionCutscene.value = null
    }

    fun hatchNewEgg(freshSpeciesId: String) {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        val eggSpecies = DigimonCatalog.getById(freshSpeciesId)
        if (eggSpecies.stage != DigimonStage.FRESH) return

        soundEngine.play(DigiviceSoundEffect.HATCH)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val resetPartner = LocalPartner(
                id = partner.id,
                userId = currentUserId,
                speciesId = eggSpecies.id,
                nickname = eggSpecies.name,
                stage = eggSpecies.stage.name,
                level = 1,
                xp = 0,
                hunger = 85,
                happiness = 90,
                energy = 100,
                hygiene = 100,
                discipline = 50,
                strength = eggSpecies.baseStrength,
                agility = eggSpecies.baseAgility,
                defense = eggSpecies.baseDefense,
                wins = 0,
                losses = 0,
                battlesFought = 0,
                trainingCount = 0,
                mealsFed = 0,
                careMistakes = 0,
                poopCount = 0,
                sleeping = false,
                sick = false,
                evolutionsCount = 0,
                updatedAtMillis = now
            )
            val unlock = syncRepository.unlockOrUpdateSpecies(currentUserId, eggSpecies.id, 1, true)
            val unlockedCount = syncRepository.getUnlockedCount(currentUserId)
            val updatedStats = stats.copy(
                unlockedSpeciesCount = unlockedCount,
                updatedAtMillis = now
            )
            syncRepository.saveLocalAndSync(resetPartner, updatedStats, unlockUpdate = unlock)
            playTransientAnim(SpriteAnimationState.HAPPY, "Hatched a new ${eggSpecies.name} Digi-Egg!")
        }
    }

    fun startBattle(opponent: DigimonSpecies) {
        val partner = uiState.value.partner ?: return
        val stats = uiState.value.stats ?: return
        if (partner.sleeping) {
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            _statusBanner.value = "Wake ${partner.nickname} up before battling!"
            return
        }
        if (partner.energy < 10) {
            soundEngine.play(DigiviceSoundEffect.ALERT_CALL)
            _statusBanner.value = "Not enough energy to battle! Rest or feed Protein."
            return
        }

        val sim = BattleEngine.simulateBattle(partner, opponent)
        viewModelScope.launch {
            soundEngine.play(DigiviceSoundEffect.BATTLE_START)
            _battleArena.value = BattleArenaState(
                isInBattle = true,
                opponent = opponent,
                simulation = sim,
                currentTurnIndex = -1,
                playerHp = sim.playerMaxHp,
                opponentHp = sim.opponentMaxHp,
                playerAnim = SpriteAnimationState.IDLE,
                opponentAnim = SpriteAnimationState.IDLE,
                latestTurnText = "LINK BATTLE START! ${sim.attributeNote}",
                isFinished = false
            )
            delay(850L)

            sim.turns.forEachIndexed { idx, turn ->
                soundEngine.play(
                    if (turn.isCritical) DigiviceSoundEffect.BATTLE_CRIT else DigiviceSoundEffect.BATTLE_HIT
                )
                _battleArena.value = _battleArena.value.copy(
                    currentTurnIndex = idx,
                    playerAnim = if (turn.attackerIsPlayer) SpriteAnimationState.ATTACKING else SpriteAnimationState.HIT,
                    opponentAnim = if (turn.attackerIsPlayer) SpriteAnimationState.HIT else SpriteAnimationState.ATTACKING,
                    playerHp = turn.playerHpAfter,
                    opponentHp = turn.opponentHpAfter,
                    latestTurnText = turn.summary
                )
                delay(650L)
            }

            soundEngine.play(
                if (sim.playerWon) DigiviceSoundEffect.BATTLE_WIN else DigiviceSoundEffect.BATTLE_LOSE
            )
            _battleArena.value = _battleArena.value.copy(
                playerAnim = if (sim.playerWon) SpriteAnimationState.HAPPY else SpriteAnimationState.SICK,
                opponentAnim = if (sim.playerWon) SpriteAnimationState.HIT else SpriteAnimationState.HAPPY,
                latestTurnText = if (sim.playerWon) {
                    "VICTORY! +${sim.xpGained} XP"
                } else {
                    "DEFEATED... +${sim.xpGained} XP"
                },
                isFinished = true
            )

            val now = System.currentTimeMillis()
            val leveled = applyXp(partner, sim.xpGained)
            val updatedPartner = leveled.copy(
                energy = (leveled.energy - 12).coerceAtLeast(0),
                wins = leveled.wins + if (sim.playerWon) 1 else 0,
                losses = leveled.losses + if (sim.playerWon) 0 else 1,
                battlesFought = leveled.battlesFought + 1,
                happiness = (leveled.happiness + if (sim.playerWon) 10 else -4).coerceIn(0, 100),
                strength = leveled.strength + if (sim.playerWon) 2 else 1,
                updatedAtMillis = now
            )
            val newWins = stats.totalWins + if (sim.playerWon) 1 else 0
            val unlockedCount = syncRepository.getUnlockedCount(currentUserId)
            val newRank = TamerRank.compute(newWins, stats.totalEvolutions, unlockedCount)
            val updatedStats = stats.copy(
                totalWins = newWins,
                totalLosses = stats.totalLosses + if (sim.playerWon) 0 else 1,
                totalBattles = stats.totalBattles + 1,
                tamerRank = newRank.name,
                updatedAtMillis = now
            )
            val partnerSpecies = DigimonCatalog.getById(partner.speciesId)
            val battleLog = LocalBattleLog(
                id = "btl_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                userId = currentUserId,
                partnerId = partner.id,
                partnerSpeciesId = partner.speciesId,
                partnerName = partnerSpecies.name,
                opponentSpeciesId = opponent.id,
                opponentName = opponent.name,
                won = sim.playerWon,
                damageDealt = sim.totalDamageDealt,
                damageTaken = sim.totalDamageTaken,
                xpGained = sim.xpGained,
                timestampMillis = now
            )
            val unlock = syncRepository.unlockOrUpdateSpecies(currentUserId, updatedPartner.speciesId, updatedPartner.level, false)
            syncRepository.saveLocalAndSync(
                partner = updatedPartner,
                stats = updatedStats,
                unlockUpdate = unlock,
                battleLog = battleLog
            )
        }
    }

    fun closeBattleArena() {
        _battleArena.value = BattleArenaState()
    }

    private fun applyXp(partner: LocalPartner, gainedXp: Int): LocalPartner {
        var lvl = partner.level
        var xp = partner.xp + gainedXp
        var str = partner.strength
        var agi = partner.agility
        var def = partner.defense
        val cap = DigimonStage.fromRaw(partner.stage).maxLevelCap

        while (xp >= DigimonCatalog.xpForNextLevel(lvl) && lvl < 99) {
            xp -= DigimonCatalog.xpForNextLevel(lvl)
            lvl++
            str += 2
            agi += 2
            def += 2
            if (lvl >= cap) {
                // Allow leveling past cap slowly so player isn't blocked, or keep gaining stats
                break
            }
        }
        return partner.copy(
            level = lvl,
            xp = xp,
            strength = str,
            agility = agi,
            defense = def
        )
    }

    private data class TransientUi(
        val anim: SpriteAnimationState,
        val lcd: Boolean,
        val banner: String?,
        val syncing: Boolean,
        val syncMsg: String?
    )

    private data class StepMetaUi(
        val stepFitness: LocalStepFitness?,
        val diagnostic: StepSyncDiagnostic?,
        val syncingSteps: Boolean,
        val showBio: ShowBioProfile?,
        val loadingShowBio: Boolean
    )

    private data class WatchMetaUi(
        val watches: List<ConnectedWatchNode>,
        val theme: WearWatchFaceTheme,
        val showRing: Boolean,
        val syncingWatch: Boolean,
        val syncStatus: String?
    )

    private data class AlertPrefsUi(
        val soundEffectsEnabled: Boolean,
        val notificationsEnabled: Boolean,
        val notificationPermissionGranted: Boolean
    )

    private data class QuadPartnerSync(
        val partner: LocalPartner,
        val stepFitness: LocalStepFitness?,
        val theme: WearWatchFaceTheme,
        val showRing: Boolean
    )
}
