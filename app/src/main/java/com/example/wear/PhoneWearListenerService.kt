package com.example.wear

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.R
import com.example.data.local.DigiDatabase
import com.example.data.local.LocalPartner
import com.example.data.remote.DigiviceCloudRepository
import com.example.model.DigimonCatalog
import com.example.model.DigimonStage
import com.example.widget.DigiviceGlanceWidget
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PhoneWearListenerService : WearableListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        val path = messageEvent.path
        val payload = messageEvent.data?.decodeToString().orEmpty()
        serviceScope.launch {
            when (path) {
                PhoneWearDataSync.PATH_CARE_ACTION -> handleCareActionFromWatch(payload)
                PhoneWearDataSync.PATH_REQUEST_SYNC -> pushLatestSnapshot()
            }
        }
    }

    private suspend fun handleCareActionFromWatch(action: String) {
        val dao = DigiDatabase.getInstance(applicationContext).digiDao()
        val uid = Firebase.auth.currentUser?.uid
        val partner = if (!uid.isNullOrBlank()) {
            dao.getActivePartnerOnce(uid) ?: dao.getMostRecentPartnerOnce()
        } else {
            dao.getMostRecentPartnerOnce()
        } ?: return

        val stats = dao.getPlayerStatsOnce(partner.userId) ?: dao.getMostRecentPlayerStatsOnce()
        val now = System.currentTimeMillis()

        val (updatedPartner, updatedStats) = when (action.uppercase()) {
            "FEED" -> {
                if (partner.sleeping) partner to stats
                else {
                    val leveled = applyXp(partner, 15)
                    leveled.copy(
                        hunger = (leveled.hunger + 24).coerceAtMost(100),
                        happiness = (leveled.happiness + 8).coerceAtMost(100),
                        mealsFed = leveled.mealsFed + 1,
                        strength = leveled.strength + 1,
                        updatedAtMillis = now
                    ) to stats?.copy(totalMealsFed = stats.totalMealsFed + 1, updatedAtMillis = now)
                }
            }
            "TRAIN" -> {
                if (partner.sleeping || partner.sick || partner.energy < 15) partner to stats
                else {
                    val leveled = applyXp(partner, 26)
                    leveled.copy(
                        energy = (leveled.energy - 16).coerceAtLeast(0),
                        hunger = (leveled.hunger - 6).coerceAtLeast(0),
                        discipline = (leveled.discipline + 6).coerceAtMost(100),
                        strength = leveled.strength + 3,
                        agility = leveled.agility + 2,
                        defense = leveled.defense + 2,
                        trainingCount = leveled.trainingCount + 1,
                        updatedAtMillis = now
                    ) to stats?.copy(totalTrainings = stats.totalTrainings + 1, updatedAtMillis = now)
                }
            }
            "CLEAN" -> {
                partner.copy(
                    poopCount = 0,
                    hygiene = 100,
                    happiness = (partner.happiness + 10).coerceAtMost(100),
                    updatedAtMillis = now
                ) to stats
            }
            "SLEEP" -> {
                val nextSleep = !partner.sleeping
                partner.copy(
                    sleeping = nextSleep,
                    energy = if (!nextSleep) (partner.energy + 10).coerceAtMost(100) else partner.energy,
                    updatedAtMillis = now
                ) to stats
            }
            else -> return
        }

        dao.upsertPartner(updatedPartner)
        if (updatedStats != null) {
            dao.upsertPlayerStats(updatedStats)
        }
        runCatching { DigiviceGlanceWidget().updateAll(applicationContext) }

        if (!uid.isNullOrBlank() && uid == updatedPartner.userId) {
            runCatching {
                val dbId = applicationContext.getString(R.string.firestore_database_id)
                val cloud = DigiviceCloudRepository(FirebaseFirestore.getInstance(dbId))
                cloud.upsertPartner(updatedPartner)
                if (updatedStats != null) cloud.upsertTamerProfile(updatedStats)
            }
        }

        val stepFitness = dao.getStepFitnessOnce(updatedPartner.userId) ?: dao.getMostRecentStepFitnessOnce()
        val prefs = applicationContext.getSharedPreferences(PREFS_WATCH_COMPANION, Context.MODE_PRIVATE)
        val theme = WearWatchFaceTheme.fromId(prefs.getString(KEY_WATCH_THEME, WearWatchFaceTheme.OLIVE_LCD.id))
        val showRing = prefs.getBoolean(KEY_WATCH_SHOW_RING, true)
        PhoneWearDataSync.pushPartnerStateToWatch(applicationContext, updatedPartner, stepFitness, theme, showRing)
    }

    private suspend fun pushLatestSnapshot() {
        val dao = DigiDatabase.getInstance(applicationContext).digiDao()
        val uid = Firebase.auth.currentUser?.uid
        val partner = if (!uid.isNullOrBlank()) {
            dao.getActivePartnerOnce(uid) ?: dao.getMostRecentPartnerOnce()
        } else {
            dao.getMostRecentPartnerOnce()
        } ?: return

        val stepFitness = dao.getStepFitnessOnce(partner.userId) ?: dao.getMostRecentStepFitnessOnce()
        val prefs = applicationContext.getSharedPreferences(PREFS_WATCH_COMPANION, Context.MODE_PRIVATE)
        val theme = WearWatchFaceTheme.fromId(prefs.getString(KEY_WATCH_THEME, WearWatchFaceTheme.OLIVE_LCD.id))
        val showRing = prefs.getBoolean(KEY_WATCH_SHOW_RING, true)
        PhoneWearDataSync.pushPartnerStateToWatch(applicationContext, partner, stepFitness, theme, showRing)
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
            if (lvl >= cap) break
        }
        return partner.copy(level = lvl, xp = xp, strength = str, agility = agi, defense = def)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val PREFS_WATCH_COMPANION = "watch_companion_prefs"
        const val KEY_WATCH_THEME = "watch_theme"
        const val KEY_WATCH_SHOW_RING = "watch_show_ring"
    }
}
