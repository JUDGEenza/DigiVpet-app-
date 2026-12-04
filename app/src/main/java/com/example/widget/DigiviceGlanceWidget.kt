package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.local.DigiDatabase
import com.example.data.local.LocalPartner
import com.example.data.local.LocalPlayerStats
import com.example.data.local.LocalStepFitness
import com.example.data.remote.DigiviceCloudRepository
import com.example.model.DigimonCatalog
import com.example.model.DigimonSpecies
import com.example.model.DigimonStage
import com.example.ui.sprite.DigimonSprites
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DigiviceGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, MEDIUM_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            loadWidgetSnapshot(context)
        }
        val spriteBitmap = renderSpriteBitmap(
            species = snapshot.species,
            sleeping = snapshot.partner?.sleeping == true
        )

        provideContent {
            DigiviceWidgetContent(
                snapshot = snapshot,
                spriteBitmap = spriteBitmap
            )
        }
    }

    private fun loadWidgetSnapshot(context: Context): WidgetPartnerSnapshot {
        val dao = DigiDatabase.getInstance(context).digiDao()
        val uid = Firebase.auth.currentUser?.uid
        val partner = kotlinx.coroutines.runBlocking {
            if (!uid.isNullOrBlank()) {
                dao.getActivePartnerOnce(uid) ?: dao.getMostRecentPartnerOnce()
            } else {
                dao.getMostRecentPartnerOnce()
            }
        }
        val stepFitness = kotlinx.coroutines.runBlocking {
            val targetUid = partner?.userId ?: uid
            if (!targetUid.isNullOrBlank()) {
                dao.getStepFitnessOnce(targetUid) ?: dao.getMostRecentStepFitnessOnce()
            } else {
                dao.getMostRecentStepFitnessOnce()
            }
        }
        val species = if (partner != null) {
            DigimonCatalog.getById(partner.speciesId)
        } else {
            DigimonCatalog.getById("botamon")
        }
        val evolutionReady = partner != null && DigimonCatalog.readyEvolutions(partner).isNotEmpty()
        return WidgetPartnerSnapshot(
            partner = partner,
            species = species,
            evolutionReady = evolutionReady,
            stepFitness = stepFitness
        )
    }

    private fun renderSpriteBitmap(species: DigimonSpecies, sleeping: Boolean): Bitmap {
        val sizePx = 96
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
        val canvas = Canvas(bitmap)

        // Classic 90s olive-green LCD background
        val bgColor = if (sleeping) 0xFF4F6637.toInt() else 0xFF9BBC6F.toInt()
        canvas.drawColor(bgColor)

        val frames = DigimonSprites.getFrames(species.spriteKey)
        val grid = frames.frameA
        val px = sizePx / 18f
        val offset = px

        val paint = Paint().apply { isAntiAlias = false }
        for (row in grid.indices) {
            val line = grid[row]
            for (col in line.indices) {
                val ch = line[col]
                if (ch == '.') continue
                paint.color = when (ch) {
                    '#' -> 0xFF1A2914.toInt()
                    '1' -> 0xFF283D1F.toInt()
                    '2' -> 0xFF446134.toInt()
                    '3' -> 0xFF6B8A4E.toInt()
                    '4' -> 0xFFC5DF9B.toInt()
                    else -> 0xFF1A2914.toInt()
                }
                val left = offset + col * px
                val top = offset + row * px
                canvas.drawRect(left, top, left + px + 0.5f, top + px + 0.5f, paint)
            }
        }
        return bitmap
    }

    @Composable
    private fun DigiviceWidgetContent(
        snapshot: WidgetPartnerSnapshot,
        spriteBitmap: Bitmap
    ) {
        val size = LocalSize.current
        val isWide = size.width >= MEDIUM_SIZE.width
        val partner = snapshot.partner
        val stageLabel = if (partner != null) {
            DigimonStage.fromRaw(partner.stage).label.uppercase()
        } else {
            "UNLINKED"
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF1E293B))
                .cornerRadius(android.R.dimen.system_app_widget_background_radius)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Top LCD Row (tapping opens MainActivity)
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Recessed 90s LCD Sprite Box
                Box(
                    modifier = GlanceModifier
                        .size(if (isWide) 68.dp else 56.dp)
                        .background(Color(0xFF0F172A))
                        .cornerRadius(12.dp)
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(spriteBitmap),
                        contentDescription = snapshot.species.name,
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(9.dp)
                    )
                }

                Spacer(modifier = GlanceModifier.width(10.dp))

                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = (partner?.nickname ?: "DIGIVPET").uppercase(),
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFF8FAFC)),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        if (snapshot.evolutionReady) {
                            Text(
                                text = "EVO!",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFF59E0B)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    if (partner != null) {
                        Text(
                            text = "LV.${partner.level} • $stageLabel",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF22D3EE)),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        val statusTag = when {
                            partner.sick -> "SICK!"
                            partner.sleeping -> "SLEEPING"
                            partner.poopCount > 0 -> "POOP x${partner.poopCount}"
                            else -> "HAPPY ${partner.happiness}%"
                        }
                        Text(
                            text = "HNG ${partner.hunger}% • NRG ${partner.energy}% • $statusTag",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFCBD5E1)),
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                        val stepFit = snapshot.stepFitness
                        if (stepFit != null) {
                            Text(
                                text = "STP ${stepFit.todaySteps} • FIT ${stepFit.fitnessScore}%",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF10B981)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
                            text = "Tap to sign in & link your partner",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF94A3B8)),
                                fontSize = 11.sp
                            ),
                            maxLines = 2
                        )
                    }
                }
            }

            if (partner != null) {
                Spacer(modifier = GlanceModifier.height(8.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WidgetActionPill(
                        label = "FEED",
                        accent = Color(0xFFF59E0B),
                        onClick = actionRunCallback<FeedWidgetAction>(),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    if (isWide) {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        WidgetActionPill(
                            label = "TRAIN",
                            accent = Color(0xFF10B981),
                            onClick = actionRunCallback<TrainWidgetAction>(),
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        val cleanOrSleepLabel = when {
                            partner.poopCount > 0 -> "CLEAN"
                            partner.sleeping -> "WAKE"
                            else -> "SLEEP"
                        }
                        WidgetActionPill(
                            label = cleanOrSleepLabel,
                            accent = Color(0xFF22D3EE),
                            onClick = actionRunCallback<CleanOrSleepWidgetAction>(),
                            modifier = GlanceModifier.defaultWeight()
                        )
                    } else {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        WidgetActionPill(
                            label = "OPEN",
                            accent = Color(0xFF22D3EE),
                            onClick = actionStartActivity<MainActivity>(),
                            modifier = GlanceModifier.defaultWeight()
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun WidgetActionPill(
        label: String,
        accent: Color,
        onClick: androidx.glance.action.Action,
        modifier: GlanceModifier = GlanceModifier
    ) {
        Box(
            modifier = modifier
                .height(34.dp)
                .background(Color(0xFF0F172A))
                .cornerRadius(10.dp)
                .clickable(onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = ColorProvider(accent),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    data class WidgetPartnerSnapshot(
        val partner: LocalPartner?,
        val species: DigimonSpecies,
        val evolutionReady: Boolean,
        val stepFitness: LocalStepFitness? = null
    )

    companion object {
        private val COMPACT_SIZE = DpSize(180.dp, 110.dp)
        private val MEDIUM_SIZE = DpSize(250.dp, 140.dp)
    }
}

private enum class WidgetCareActionType {
    FEED,
    TRAIN,
    CLEAN_OR_SLEEP
}

private suspend fun performWidgetCareAction(
    context: Context,
    glanceId: GlanceId,
    actionType: WidgetCareActionType
) {
    withContext(Dispatchers.IO) {
        val dao = DigiDatabase.getInstance(context).digiDao()
        val uid = Firebase.auth.currentUser?.uid
        val partner = if (!uid.isNullOrBlank()) {
            dao.getActivePartnerOnce(uid) ?: dao.getMostRecentPartnerOnce()
        } else {
            dao.getMostRecentPartnerOnce()
        } ?: return@withContext

        val stats = dao.getPlayerStatsOnce(partner.userId)
            ?: dao.getMostRecentPlayerStatsOnce()
        val now = System.currentTimeMillis()

        val (updatedPartner, updatedStats) = when (actionType) {
            WidgetCareActionType.FEED -> {
                if (partner.sleeping) {
                    partner to stats
                } else {
                    val leveled = applyWidgetXp(partner, 15)
                    val p = leveled.copy(
                        hunger = (leveled.hunger + 24).coerceAtMost(100),
                        happiness = (leveled.happiness + 8).coerceAtMost(100),
                        mealsFed = leveled.mealsFed + 1,
                        strength = leveled.strength + 1,
                        updatedAtMillis = now
                    )
                    val s = stats?.copy(totalMealsFed = stats.totalMealsFed + 1, updatedAtMillis = now)
                    p to s
                }
            }
            WidgetCareActionType.TRAIN -> {
                if (partner.sleeping || partner.sick || partner.energy < 15) {
                    partner to stats
                } else {
                    val leveled = applyWidgetXp(partner, 26)
                    val p = leveled.copy(
                        energy = (leveled.energy - 16).coerceAtLeast(0),
                        hunger = (leveled.hunger - 6).coerceAtLeast(0),
                        discipline = (leveled.discipline + 6).coerceAtMost(100),
                        strength = leveled.strength + 3,
                        agility = leveled.agility + 2,
                        defense = leveled.defense + 2,
                        trainingCount = leveled.trainingCount + 1,
                        updatedAtMillis = now
                    )
                    val s = stats?.copy(totalTrainings = stats.totalTrainings + 1, updatedAtMillis = now)
                    p to s
                }
            }
            WidgetCareActionType.CLEAN_OR_SLEEP -> {
                val p = if (partner.poopCount > 0) {
                    partner.copy(
                        poopCount = 0,
                        hygiene = 100,
                        happiness = (partner.happiness + 10).coerceAtMost(100),
                        updatedAtMillis = now
                    )
                } else {
                    val nextSleep = !partner.sleeping
                    partner.copy(
                        sleeping = nextSleep,
                        energy = if (!nextSleep) (partner.energy + 10).coerceAtMost(100) else partner.energy,
                        updatedAtMillis = now
                    )
                }
                p to stats
            }
        }

        dao.upsertPartner(updatedPartner)
        if (updatedStats != null) {
            dao.upsertPlayerStats(updatedStats)
        }

        // Best-effort cloud sync when user is authenticated
        if (!uid.isNullOrBlank() && uid == updatedPartner.userId) {
            runCatching {
                val cloud = DigiviceCloudRepository(context)
                cloud.upsertPartner(updatedPartner)
                if (updatedStats != null) {
                    cloud.upsertTamerProfile(updatedStats)
                }
            }
        }
    }
    DigiviceGlanceWidget().update(context, glanceId)
}

private fun applyWidgetXp(partner: LocalPartner, gainedXp: Int): LocalPartner {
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
    return partner.copy(
        level = lvl,
        xp = xp,
        strength = str,
        agility = agi,
        defense = def
    )
}

class FeedWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        performWidgetCareAction(context, glanceId, WidgetCareActionType.FEED)
    }
}

class TrainWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        performWidgetCareAction(context, glanceId, WidgetCareActionType.TRAIN)
    }
}

class CleanOrSleepWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        performWidgetCareAction(context, glanceId, WidgetCareActionType.CLEAN_OR_SLEEP)
    }
}
