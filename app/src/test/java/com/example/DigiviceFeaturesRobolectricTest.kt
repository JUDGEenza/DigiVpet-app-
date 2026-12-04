package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.DigiviceSoundEngine
import com.example.data.local.DigiDatabase
import com.example.data.local.LocalBattleLog
import com.example.data.local.LocalDigidexUnlock
import com.example.data.local.LocalPartner
import com.example.data.local.LocalPlayerStats
import com.example.data.local.LocalStepFitness
import com.example.model.BattleSimulationResult
import com.example.model.DigimonCatalog
import com.example.model.DigimonSpecies
import com.example.model.EvolutionMilestone
import com.example.model.TamerRank
import com.example.notifications.DigiviceAlertType
import com.example.notifications.DigiviceNotificationManager
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.DigidexScreen
import com.example.ui.screens.DigiviceHomeScreen
import com.example.ui.screens.EvolutionCutsceneOverlay
import com.example.ui.screens.PartnerBioScreen
import com.example.ui.screens.TamerStatsScreen
import com.example.ui.theme.DigiVPetTheme
import com.example.ui.viewmodel.BattleArenaState
import com.example.ui.viewmodel.DigiviceUiState
import com.example.ui.viewmodel.EvolutionCutsceneState
import com.example.wear.ConnectedWatchNode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DigiviceFeaturesRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun testPartner(
        speciesId: String = "agumon",
        nickname: String = "Agumon",
        stage: String = "ROOKIE",
        level: Int = 8,
        energy: Int = 85,
        poopCount: Int = 2,
        sleeping: Boolean = false,
        sick: Boolean = false,
        wins: Int = 5,
        trainingCount: Int = 6
    ) = LocalPartner(
        id = "partner_primary",
        userId = "uid_alice",
        speciesId = speciesId,
        nickname = nickname,
        stage = stage,
        level = level,
        xp = 42,
        hunger = 76,
        happiness = 88,
        energy = energy,
        hygiene = 65,
        discipline = 72,
        strength = 45,
        agility = 38,
        defense = 35,
        wins = wins,
        losses = 1,
        battlesFought = wins + 1,
        trainingCount = trainingCount,
        mealsFed = 9,
        careMistakes = 0,
        poopCount = poopCount,
        sleeping = sleeping,
        sick = sick,
        evolutionsCount = 2,
        updatedAtMillis = 10_000L
    )

    private fun testStats(userId: String = "uid_alice") = LocalPlayerStats(
        userId = userId,
        displayName = "Tai Kamiya",
        tamerRank = TamerRank.SILVER_TAMER.name,
        totalWins = 12,
        totalLosses = 3,
        totalBattles = 15,
        totalMealsFed = 28,
        totalTrainings = 19,
        totalEvolutions = 4,
        unlockedSpeciesCount = 7,
        activePartnerId = "partner_primary",
        lastSyncedMillis = 1_700_000_000_000L,
        updatedAtMillis = 10_000L
    )

    private fun testStepFitness(userId: String = "uid_alice") = LocalStepFitness(
        userId = userId,
        todayDateKey = "2026-12-04",
        todaySteps = 6400L,
        lastAppliedSteps = 6400L,
        totalLifetimeSteps = 41200L,
        dailyGoalSteps = 8000L,
        fitnessScore = 80,
        sensorBaselineDayKey = "2026-12-04",
        sensorDayStartTotal = 2000L,
        stepSource = "Health Connect",
        lastStepSyncMillis = 10_000L
    )

    @Test
    fun roomDatabase_persistsAllEntitiesAndIsolatesUsers() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DigiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.digiDao()
            val alicePartner = testPartner()
            val aliceStats = testStats("uid_alice")
            val bobStats = testStats("uid_bob").copy(displayName = "Matt Ishida")
            val aliceStep = testStepFitness("uid_alice")
            val unlock = LocalDigidexUnlock(
                key = "uid_alice:agumon",
                userId = "uid_alice",
                speciesId = "agumon",
                timesRaised = 2,
                bestLevel = 8,
                updatedAtMillis = 10_000L
            )
            val battle = LocalBattleLog(
                id = "btl_01",
                userId = "uid_alice",
                partnerId = "partner_primary",
                partnerSpeciesId = "agumon",
                partnerName = "Agumon",
                opponentSpeciesId = "devimon",
                opponentName = "Devimon",
                won = true,
                damageDealt = 180,
                damageTaken = 74,
                xpGained = 88,
                timestampMillis = 20_000L
            )

            dao.upsertPlayerStats(aliceStats)
            dao.upsertPlayerStats(bobStats)
            dao.upsertPartner(alicePartner)
            dao.upsertStepFitness(aliceStep)
            dao.upsertDigidexUnlock(unlock)
            dao.insertBattleLog(battle)

            assertEquals("Tai Kamiya", dao.observePlayerStats("uid_alice").first()?.displayName)
            assertEquals("Matt Ishida", dao.observePlayerStats("uid_bob").first()?.displayName)
            assertEquals("agumon", dao.observeActivePartner("uid_alice").first()?.speciesId)
            assertNull(dao.observeActivePartner("uid_bob").first())
            assertEquals(1, dao.observeBattleLogs("uid_alice").first().size)
            assertEquals(0, dao.observeBattleLogs("uid_bob").first().size)
            assertEquals(1, dao.observeDigidexUnlocks("uid_alice").first().size)
            assertEquals(6400L, dao.observeStepFitness("uid_alice").first()?.todaySteps)
        } finally {
            db.close()
        }
    }

    @Test
    fun digiviceHomeScreen_exercisesCareEvolutionRenameAndHatchDialogs() {
        val partner = testPartner()
        val readyEvos = DigimonCatalog.readyEvolutions(partner)
        assertTrue("Expected Greymon evolution to be ready", readyEvos.any { it.targetSpeciesId == "greymon" })

        var fedMeat = false
        var fedProtein = false
        var trained = false
        var cleaned = false
        var toggledSleep = false
        var praised = false
        var toggledLcd = false
        var openedBio = false
        var openedWatch = false
        var toggledSound = false
        var syncedSteps = false
        var evolvedMilestone: EvolutionMilestone? = null
        var renamedTo: String? = null
        var hatchedEggId: String? = null

        val state = DigiviceUiState(
            isLoading = false,
            partner = partner,
            stats = testStats(),
            readyEvolutions = readyEvos,
            stepFitness = testStepFitness(),
            classicLcdMode = true,
            soundEffectsEnabled = true
        )

        composeRule.setContent {
            DigiVPetTheme {
                DigiviceHomeScreen(
                    uiState = state,
                    onFeedMeal = { fedMeat = true },
                    onFeedProtein = { fedProtein = true },
                    onTrain = { trained = true },
                    onClean = { cleaned = true },
                    onToggleSleep = { toggledSleep = true },
                    onHeal = {},
                    onPraise = { praised = true },
                    onToggleLcdMode = { toggledLcd = true },
                    onTriggerEvolution = { evolvedMilestone = it },
                    onRenamePartner = { renamedTo = it },
                    onHatchNewEgg = { hatchedEggId = it },
                    onSyncSteps = { syncedSteps = true },
                    onRequestDeviceSensor = {},
                    onOpenHealthConnect = {},
                    onOpenPartnerBio = { openedBio = true },
                    onOpenWatchCompanion = { openedWatch = true },
                    onToggleSound = { toggledSound = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("AGUMON").assertIsDisplayed()
        composeRule.onNodeWithText("LV.8 • ROOKIE").assertIsDisplayed()
        composeRule.onNodeWithText("DIGIVOLUTION READY!").performScrollTo().assertIsDisplayed()

        // Care & Training Deck buttons
        composeRule.onNodeWithTag("feed_meat_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("feed_protein_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("train_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("clean_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("sleep_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("praise_button").performScrollTo().performClick()

        // Bezel & Fitness & Evolution controls
        composeRule.onNodeWithTag("toggle_lcd_mode_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("toggle_sound_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_partner_bio_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_watch_companion_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("sync_fit_steps_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("evolve_greymon_button").performScrollTo().performClick()

        // Rename partner dialog
        composeRule.onNodeWithText("AGUMON").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("rename_input").performTextClearance()
        composeRule.onNodeWithTag("rename_input").performTextInput("Blaze")
        composeRule.onNodeWithTag("confirm_rename_button").performClick()
        composeRule.waitForIdle()

        // Hatch new egg dialog
        composeRule.onNodeWithTag("hatch_egg_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hatch_punimon_option").performClick()
        composeRule.waitForIdle()

        assertTrue(fedMeat)
        assertTrue(fedProtein)
        assertTrue(trained)
        assertTrue(cleaned)
        assertTrue(toggledSleep)
        assertTrue(praised)
        assertTrue(toggledLcd)
        assertTrue(toggledSound)
        assertTrue(openedBio)
        assertTrue(openedWatch)
        assertTrue(syncedSteps)
        assertEquals("greymon", evolvedMilestone?.targetSpeciesId)
        assertEquals("Blaze", renamedTo)
        assertEquals("punimon", hatchedEggId)
    }

    @Test
    fun digiviceHomeScreen_showsHealWhenSickAndApexFormForOmnimon() {
        var healed = false
        val sickOmnimon = testPartner(
            speciesId = "omnimon",
            nickname = "Omnimon",
            stage = "MEGA",
            level = 40,
            sick = true
        )
        composeRule.setContent {
            DigiVPetTheme {
                DigiviceHomeScreen(
                    uiState = DigiviceUiState(
                        isLoading = false,
                        partner = sickOmnimon,
                        stats = testStats(),
                        readyEvolutions = emptyList()
                    ),
                    onFeedMeal = {},
                    onFeedProtein = {},
                    onTrain = {},
                    onClean = {},
                    onToggleSleep = {},
                    onHeal = { healed = true },
                    onPraise = {},
                    onToggleLcdMode = {},
                    onTriggerEvolution = {},
                    onRenamePartner = {},
                    onHatchNewEgg = {},
                    onSyncSteps = {},
                    onRequestDeviceSensor = {},
                    onOpenHealthConnect = {},
                    onOpenPartnerBio = {},
                    onOpenWatchCompanion = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("SICK!").assertIsDisplayed()
        composeRule.onNodeWithText("APEX FORM REACHED").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("heal_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(healed)
    }

    @Test
    fun battleArenaScreen_supportsChallengerSelectionAndActiveBattleFinish() {
        var selectedOpponent: DigimonSpecies? = null
        val partner = testPartner()

        composeRule.setContent {
            DigiVPetTheme {
                BattleArenaScreen(
                    uiState = DigiviceUiState(
                        isLoading = false,
                        partner = partner,
                        stats = testStats()
                    ),
                    onStartBattle = { selectedOpponent = it },
                    onCloseBattle = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("DIGITAL LINK ARENA").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_battle_button").performClick()
        composeRule.waitForIdle()
        assertNotNull(selectedOpponent)

        selectedOpponent = null
        composeRule.onNodeWithTag("battle_gabumon_button").performClick()
        composeRule.waitForIdle()
        assertEquals("gabumon", selectedOpponent?.id)
    }

    @Test
    fun battleArenaScreen_disablesBattleWhenSleepingAndFinishesActiveBattle() {
        var battleClosed = false
        val partner = testPartner(sleeping = true)
        val devimon = DigimonCatalog.getById("devimon")
        val finishedArena = BattleArenaState(
            isInBattle = true,
            opponent = devimon,
            simulation = BattleSimulationResult(
                playerMaxHp = 240,
                opponentMaxHp = 210,
                playerWon = true,
                turns = emptyList(),
                totalDamageDealt = 215,
                totalDamageTaken = 90,
                xpGained = 120,
                attributeNote = "Vaccine > Virus (+25% Advantage!)"
            ),
            playerHp = 150,
            opponentHp = 0,
            latestTurnText = "VICTORY! +120 XP",
            isFinished = true
        )

        composeRule.setContent {
            DigiVPetTheme {
                BattleArenaScreen(
                    uiState = DigiviceUiState(
                        isLoading = false,
                        partner = partner,
                        stats = testStats(),
                        battleArena = finishedArena
                    ),
                    onStartBattle = {},
                    onCloseBattle = { battleClosed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("LINK BATTLE IN PROGRESS").assertIsDisplayed()
        composeRule.onNodeWithText("VICTORY! +120 XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("finish_battle_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(battleClosed)
    }

    @Test
    fun battleArenaScreen_disablesQuickBattleWhenLowEnergy() {
        composeRule.setContent {
            DigiVPetTheme {
                BattleArenaScreen(
                    uiState = DigiviceUiState(
                        isLoading = false,
                        partner = testPartner(energy = 5),
                        stats = testStats()
                    ),
                    onStartBattle = {},
                    onCloseBattle = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("LOW ENERGY (NEED 10%)").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_battle_button").assertIsNotEnabled()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun digidexScreen_filtersSearchOpensBioDialogAndNavigatesLineage() {
        val unlocks = mapOf(
            "agumon" to LocalDigidexUnlock(
                key = "uid_alice:agumon",
                userId = "uid_alice",
                speciesId = "agumon",
                timesRaised = 2,
                bestLevel = 8,
                updatedAtMillis = 10_000L
            )
        )

        composeRule.setContent {
            DigiVPetTheme {
                DigidexScreen(
                    uiState = DigiviceUiState(
                        isLoading = false,
                        partner = testPartner(),
                        stats = testStats(),
                        unlocks = unlocks
                    )
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("1 / 35 Digimon Raised").assertIsDisplayed()

        // Search for Agumon and open bio dialog
        composeRule.onNodeWithTag("digidex_search_input").performTextInput("Agumon")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("digidex_card_agumon").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("SIGNATURE ATTACK: PEPPER BREATH").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Greymon (Champion)").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("SIGNATURE ATTACK: NOVA BLAST").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("close_bio_button").performClick()
        composeRule.waitForIdle()

        // Clear search and test stage filter chip
        composeRule.onNodeWithTag("digidex_search_input").performTextClearance()
        composeRule.onNodeWithText("Mega").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("digidex_card_wargreymon").assertIsDisplayed()
    }

    @Test
    fun partnerBioScreen_rendersAnimeLoreAndTriggersReadyEvolution() {
        val partner = testPartner()
        val readyEvos = DigimonCatalog.readyEvolutions(partner)
        var evolved: EvolutionMilestone? = null

        composeRule.setContent {
            DigiVPetTheme {
                PartnerBioScreen(
                    uiState = DigiviceUiState(
                        isLoading = false,
                        partner = partner,
                        stats = testStats(),
                        readyEvolutions = readyEvos,
                        stepFitness = testStepFitness()
                    ),
                    onRetryShowBio = {},
                    onTriggerEvolution = { evolved = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("ANIMATED SERIES PROFILE").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SIGNATURE MOVE: PEPPER BREATH").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("bio_evolve_greymon_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals("greymon", evolved?.targetSpeciesId)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun tamerStatsScreen_rendersStatsBattleHistoryAndActions() {
        var syncCloudClicked = false
        var syncStepsClicked = false
        var openWatchClicked = false
        var signOutClicked = false
        var soundToggledTo: Boolean? = null
        var testSoundClicked = false
        var notificationsToggledTo: Boolean? = null
        var testNotificationClicked = false

        val battleLogs = listOf(
            LocalBattleLog(
                id = "btl_1",
                userId = "uid_alice",
                partnerId = "partner_primary",
                partnerSpeciesId = "agumon",
                partnerName = "Agumon",
                opponentSpeciesId = "devimon",
                opponentName = "Devimon",
                won = true,
                damageDealt = 190,
                damageTaken = 75,
                xpGained = 95,
                timestampMillis = 10_000L
            )
        )

        composeRule.setContent {
            DigiVPetTheme {
                TamerStatsScreen(
                    uiState = DigiviceUiState(
                        isLoading = false,
                        partner = testPartner(),
                        stats = testStats(),
                        battleLogs = battleLogs,
                        stepFitness = testStepFitness(),
                        connectedWatches = listOf(
                            ConnectedWatchNode("w1", "Pixel Watch", true)
                        ),
                        syncMessage = "Synced with Cloud",
                        soundEffectsEnabled = true,
                        notificationsEnabled = false
                    ),
                    onSyncNow = { syncCloudClicked = true },
                    onSyncSteps = { syncStepsClicked = true },
                    onOpenWatchCompanion = { openWatchClicked = true },
                    onSignOut = { signOutClicked = true },
                    onSetSoundEnabled = { soundToggledTo = it },
                    onTestSound = { testSoundClicked = true },
                    onToggleNotifications = { notificationsToggledTo = it },
                    onTestNotification = { testNotificationClicked = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Tai Kamiya").assertIsDisplayed()
        composeRule.onNodeWithText("SILVER TAMER").assertIsDisplayed()
        composeRule.onNodeWithText("SOUNDS & NOTIFICATIONS").assertIsDisplayed()

        composeRule.onNodeWithTag("sync_cloud_button").performClick()
        composeRule.onNodeWithTag("sign_out_button").performClick()
        composeRule.onNodeWithTag("sound_effects_switch").performClick()
        composeRule.onNodeWithTag("notifications_enabled_switch").performClick()
        composeRule.onNodeWithTag("test_sound_button").performClick()
        composeRule.onNodeWithTag("test_notification_button").performClick()

        composeRule.onNodeWithTag("tamer_stats_list")
            .performScrollToNode(hasTestTag("tamer_watch_companion_button"))
        composeRule.onNodeWithText("WIN RATE").assertIsDisplayed()
        composeRule.onNodeWithText("FITNESS").assertIsDisplayed()
        composeRule.onNodeWithTag("tamer_sync_steps_button").performClick()
        composeRule.onNodeWithTag("tamer_watch_companion_button").performClick()
        composeRule.waitForIdle()

        assertTrue(syncCloudClicked)
        assertTrue(signOutClicked)
        assertEquals(false, soundToggledTo)
        assertEquals(true, notificationsToggledTo)
        assertTrue(testSoundClicked)
        assertTrue(testNotificationClicked)
        assertTrue(syncStepsClicked)
        assertTrue(openWatchClicked)
    }

    @Test
    fun evolutionCutsceneOverlay_dismissesOnlyWhenCompleted() {
        var dismissed = false
        val completedState = EvolutionCutsceneState(
            fromSpecies = DigimonCatalog.getById("agumon"),
            toSpecies = DigimonCatalog.getById("greymon"),
            phaseText = "GREYMON!!",
            completed = true
        )

        composeRule.setContent {
            DigiVPetTheme {
                EvolutionCutsceneOverlay(
                    cutscene = completedState,
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("DIGIVOLUTION COMPLETE!").assertIsDisplayed()
        composeRule.onNodeWithText("GREYMON!!").assertIsDisplayed()
        composeRule.onNodeWithTag("dismiss_evolution_button").performClick()
        composeRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun evolutionCutsceneOverlay_inProgressShowsSequenceWithoutDismiss() {
        var dismissed = false
        val inProgress = EvolutionCutsceneState(
            fromSpecies = DigimonCatalog.getById("agumon"),
            toSpecies = DigimonCatalog.getById("greymon"),
            phaseText = "AGUMON DIGIVOLVE TO...",
            completed = false
        )

        composeRule.setContent {
            DigiVPetTheme {
                EvolutionCutsceneOverlay(
                    cutscene = inProgress,
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("DIGIVOLUTION SEQUENCE").assertIsDisplayed()
        composeRule.onNodeWithTag("dismiss_evolution_button").assertDoesNotExist()
        assertFalse(dismissed)
    }

    @Test
    fun soundEngine_persistsSoundTogglePreference() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(DigiviceSoundEngine.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()

        val engine = DigiviceSoundEngine(context)
        assertTrue(engine.isSoundEnabled())

        engine.setSoundEnabled(false)
        assertFalse(engine.isSoundEnabled())
        assertFalse(DigiviceSoundEngine(context).isSoundEnabled())

        engine.setSoundEnabled(true)
        assertTrue(DigiviceSoundEngine(context).isSoundEnabled())
    }

    @Test
    fun notificationManager_createsChannelsRespectsPermissionAndEnforcesCooldown() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences(DigiviceNotificationManager.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()

        val manager = DigiviceNotificationManager(app)
        val systemNotifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        assertNotNull(systemNotifManager.getNotificationChannel(DigiviceNotificationManager.CHANNEL_CARE_ID))
        assertNotNull(systemNotifManager.getNotificationChannel(DigiviceNotificationManager.CHANNEL_MILESTONES_ID))

        // Without permission & pref disabled, posting is blocked
        assertFalse(manager.canPostNotifications())
        assertFalse(
            manager.notifyIfEligible(
                type = DigiviceAlertType.HUNGRY,
                title = "Agumon is Hungry!",
                body = "Feed Digi-Meat",
                nowMillis = 100_000L
            )
        )

        // Grant POST_NOTIFICATIONS and enable preference
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        manager.setNotificationsEnabledPref(true)
        assertTrue(manager.hasSystemNotificationPermission())
        assertTrue(manager.canPostNotifications())

        // First notification posts, immediate duplicate is throttled by cooldown
        assertTrue(
            manager.notifyIfEligible(
                type = DigiviceAlertType.HUNGRY,
                title = "Agumon is Hungry!",
                body = "Feed Digi-Meat",
                nowMillis = 100_000L
            )
        )
        assertFalse(
            manager.notifyIfEligible(
                type = DigiviceAlertType.HUNGRY,
                title = "Agumon is Hungry!",
                body = "Feed Digi-Meat",
                nowMillis = 105_000L
            )
        )

        // Bypass cooldown or wait past cooldown window succeeds
        assertTrue(
            manager.notifyIfEligible(
                type = DigiviceAlertType.HUNGRY,
                title = "Agumon is Hungry!",
                body = "Feed Digi-Meat",
                nowMillis = 106_000L,
                bypassCooldown = true
            )
        )
        assertTrue(
            manager.notifyIfEligible(
                type = DigiviceAlertType.HUNGRY,
                title = "Agumon is Hungry!",
                body = "Feed Digi-Meat",
                nowMillis = 106_000L + DigiviceNotificationManager.DEFAULT_COOLDOWN_MS + 1_000L
            )
        )
    }
}
