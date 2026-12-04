package com.example.wear

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream

data class WearPartnerSnapshot(
    val speciesId: String = "agumon",
    val speciesName: String = "Agumon",
    val nickname: String = "Agumon",
    val stage: String = "ROOKIE",
    val level: Int = 1,
    val xp: Int = 0,
    val hunger: Int = 80,
    val happiness: Int = 80,
    val energy: Int = 85,
    val discipline: Int = 55,
    val fitnessScore: Int = 0,
    val todaySteps: Long = 0L,
    val poopCount: Int = 0,
    val sleeping: Boolean = false,
    val sick: Boolean = false,
    val evolutionReady: Boolean = false,
    val themeId: String = "olive_lcd",
    val showStepRing: Boolean = true,
    val updatedAtMillis: Long = 0L,
    val spriteRevision: Long = 0L
)

object WearPartnerStore {
    private const val PREFS_NAME = "digivpet_wear_partner_prefs"
    private const val SPRITE_FILENAME = "partner_sprite.png"
    private const val SPRITE_TMP_FILENAME = "partner_sprite.png.tmp"

    private val _state = MutableStateFlow<WearPartnerSnapshot?>(null)

    fun observe(context: Context): StateFlow<WearPartnerSnapshot?> {
        if (_state.value == null) {
            _state.value = load(context)
        }
        return _state.asStateFlow()
    }

    fun load(context: Context): WearPartnerSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val snapshot = WearPartnerSnapshot(
            speciesId = prefs.getString("speciesId", "agumon") ?: "agumon",
            speciesName = prefs.getString("speciesName", "Agumon") ?: "Agumon",
            nickname = (prefs.getString("nickname", "Agumon") ?: "Agumon").ifBlank { "Agumon" },
            stage = prefs.getString("stage", "ROOKIE") ?: "ROOKIE",
            level = prefs.getInt("level", 1).coerceAtLeast(1),
            xp = prefs.getInt("xp", 0).coerceAtLeast(0),
            hunger = prefs.getInt("hunger", 80).coerceIn(0, 100),
            happiness = prefs.getInt("happiness", 80).coerceIn(0, 100),
            energy = prefs.getInt("energy", 85).coerceIn(0, 100),
            discipline = prefs.getInt("discipline", 55).coerceIn(0, 100),
            fitnessScore = prefs.getInt("fitnessScore", 0).coerceIn(0, 100),
            todaySteps = prefs.getLong("todaySteps", 0L).coerceAtLeast(0L),
            poopCount = prefs.getInt("poopCount", 0).coerceAtLeast(0),
            sleeping = prefs.getBoolean("sleeping", false),
            sick = prefs.getBoolean("sick", false),
            evolutionReady = prefs.getBoolean("evolutionReady", false),
            themeId = prefs.getString("themeId", "olive_lcd") ?: "olive_lcd",
            showStepRing = prefs.getBoolean("showStepRing", true),
            updatedAtMillis = prefs.getLong("updatedAtMillis", 0L),
            spriteRevision = prefs.getLong("spriteRevision", 0L)
        )
        _state.value = snapshot
        return snapshot
    }

    fun save(context: Context, snapshot: WearPartnerSnapshot, spriteBitmap: Bitmap?) {
        val validBitmap = spriteBitmap?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
        val rev = if (validBitmap != null) {
            saveSpriteBitmap(context, validBitmap)
            System.currentTimeMillis()
        } else {
            snapshot.spriteRevision
        }
        val persisted = snapshot.copy(
            nickname = snapshot.nickname.ifBlank { snapshot.speciesName.ifBlank { "Agumon" } },
            spriteRevision = rev
        )
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString("speciesId", persisted.speciesId)
            .putString("speciesName", persisted.speciesName)
            .putString("nickname", persisted.nickname)
            .putString("stage", persisted.stage)
            .putInt("level", persisted.level)
            .putInt("xp", persisted.xp)
            .putInt("hunger", persisted.hunger)
            .putInt("happiness", persisted.happiness)
            .putInt("energy", persisted.energy)
            .putInt("discipline", persisted.discipline)
            .putInt("fitnessScore", persisted.fitnessScore)
            .putLong("todaySteps", persisted.todaySteps)
            .putInt("poopCount", persisted.poopCount)
            .putBoolean("sleeping", persisted.sleeping)
            .putBoolean("sick", persisted.sick)
            .putBoolean("evolutionReady", persisted.evolutionReady)
            .putString("themeId", persisted.themeId)
            .putBoolean("showStepRing", persisted.showStepRing)
            .putLong("updatedAtMillis", persisted.updatedAtMillis)
            .putLong("spriteRevision", persisted.spriteRevision)
            .apply()
        _state.value = persisted
    }

    fun loadSpriteBitmap(context: Context): Bitmap? {
        val file = File(context.filesDir, SPRITE_FILENAME)
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath)?.takeIf {
                !it.isRecycled && it.width > 0 && it.height > 0
            }
        }.getOrNull()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
        runCatching { File(context.filesDir, SPRITE_FILENAME).delete() }
        runCatching { File(context.filesDir, SPRITE_TMP_FILENAME).delete() }
        _state.value = null
    }

    private fun saveSpriteBitmap(context: Context, bitmap: Bitmap) {
        runCatching {
            val tmpFile = File(context.filesDir, SPRITE_TMP_FILENAME)
            val targetFile = File(context.filesDir, SPRITE_FILENAME)
            FileOutputStream(tmpFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
            if (targetFile.exists()) {
                targetFile.delete()
            }
            tmpFile.renameTo(targetFile)
        }
    }
}
