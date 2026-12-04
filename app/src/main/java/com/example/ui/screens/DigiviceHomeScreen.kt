package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LocalPartner
import com.example.data.local.LocalStepFitness
import com.example.health.HealthConnectAvailability
import com.example.health.StepFitnessManager
import com.example.health.StepSyncDiagnostic
import com.example.model.DigimonCatalog
import com.example.model.DigimonSpecies
import com.example.model.DigimonStage
import com.example.model.EvolutionMilestone
import com.example.model.SpriteAnimationState
import com.example.ui.sprite.PixelSpriteCanvas
import com.example.ui.theme.ColorLcdBottom
import com.example.ui.theme.ColorLcdTop
import com.example.ui.theme.DigiviceAmber
import com.example.ui.theme.DigiviceCrimson
import com.example.ui.theme.DigiviceCyan
import com.example.ui.theme.DigiviceEmerald
import com.example.ui.theme.LcdOliveDark
import com.example.ui.theme.LcdOliveLight
import com.example.ui.theme.PixelFontFamily
import com.example.ui.viewmodel.DigiviceUiState

@Composable
fun DigiviceHomeScreen(
    uiState: DigiviceUiState,
    onFeedMeal: () -> Unit,
    onFeedProtein: () -> Unit,
    onTrain: () -> Unit,
    onClean: () -> Unit,
    onToggleSleep: () -> Unit,
    onHeal: () -> Unit,
    onPraise: () -> Unit,
    onToggleLcdMode: () -> Unit,
    onTriggerEvolution: (EvolutionMilestone) -> Unit,
    onRenamePartner: (String) -> Unit,
    onHatchNewEgg: (String) -> Unit,
    onSyncSteps: () -> Unit,
    onRequestDeviceSensor: () -> Unit,
    onOpenHealthConnect: () -> Unit,
    onOpenPartnerBio: () -> Unit,
    onOpenWatchCompanion: () -> Unit,
    onToggleSound: () -> Unit = {}
) {
    val partner = uiState.partner ?: return
    val species = DigimonCatalog.getById(partner.speciesId)
    val stage = DigimonStage.fromRaw(partner.stage)

    var showRenameDialog by remember { mutableStateOf(false) }
    var showEggDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Iconic 90s Digivice Handheld Bezel
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(
                    width = 3.dp,
                    color = if (uiState.readyEvolutions.isNotEmpty()) DigiviceAmber else Color(0xFF475569)
                ),
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Bezel Top Bar: Status LED, Speaker Grille, LCD Mode Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val ledColor = when {
                                uiState.readyEvolutions.isNotEmpty() -> DigiviceAmber
                                partner.sick -> DigiviceCrimson
                                partner.sleeping -> DigiviceCyan
                                else -> DigiviceEmerald
                            }
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(ledColor)
                            )
                            Text(
                                text = "DIGIVICE D-99",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = PixelFontFamily,
                                    color = Color(0xFFCBD5E1)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0F172A),
                                border = BorderStroke(1.dp, DigiviceAmber.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenPartnerBio)
                                    .testTag("open_partner_bio_button")
                            ) {
                                Text(
                                    text = "BIO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PixelFontFamily,
                                        color = DigiviceAmber
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0F172A),
                                border = BorderStroke(1.dp, Color(0xFF334155)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onToggleLcdMode)
                                    .testTag("toggle_lcd_mode_button")
                            ) {
                                Text(
                                    text = if (uiState.classicLcdMode) "90s LCD" else "COLOR",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PixelFontFamily,
                                        color = if (uiState.classicLcdMode) LcdOliveLight else DigiviceCyan
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = onToggleSound,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .testTag("toggle_sound_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.soundEffectsEnabled) {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    },
                                    contentDescription = stringResource(R.string.sound_toggle_cd),
                                    tint = if (uiState.soundEffectsEnabled) DigiviceEmerald else Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenWatchCompanion,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("open_watch_companion_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Watch,
                                    contentDescription = "Watch Face Companion",
                                    tint = DigiviceCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { showEggDialog = true },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("hatch_egg_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Egg,
                                    contentDescription = "Hatch New Digi-Egg",
                                    tint = DigiviceAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Recessed Dot-Matrix LCD Screen
                    DigiviceLcdScreen(
                        partner = partner,
                        species = species,
                        stage = stage,
                        animState = uiState.spriteAnim,
                        classicLcdMode = uiState.classicLcdMode,
                        statusBanner = uiState.statusBanner,
                        onRenameClick = { showRenameDialog = true }
                    )

                    // Vitals Telemetry Bars
                    VitalsGrid(
                        partner = partner,
                        fitnessScore = uiState.stepFitness?.fitnessScore ?: 0
                    )
                }
            }

            // Samsung Health / Galaxy Fit Step Counter & Digimon Fitness Card
            StepFitnessSyncCard(
                stepFitness = uiState.stepFitness,
                diagnostic = uiState.stepDiagnostic,
                isSyncingSteps = uiState.isSyncingSteps,
                onSyncSteps = onSyncSteps,
                onRequestDeviceSensor = onRequestDeviceSensor,
                onOpenHealthConnect = onOpenHealthConnect
            )

            // Evolution Ready / Milestone Progress Card
            EvolutionMilestoneCard(
                partner = partner,
                species = species,
                readyEvolutions = uiState.readyEvolutions,
                onTriggerEvolution = onTriggerEvolution
            )

            // Tactile Digivice Care Controls
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, Color(0xFF283548)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "CARE & TRAINING DECK",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceCyan
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TactileActionButton(
                            icon = Icons.Default.Restaurant,
                            label = "Feed Meat",
                            tint = DigiviceAmber,
                            onClick = onFeedMeal,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("feed_meat_button")
                        )
                        TactileActionButton(
                            icon = Icons.Default.LocalCafe,
                            label = "Protein",
                            tint = DigiviceCyan,
                            onClick = onFeedProtein,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("feed_protein_button")
                        )
                        TactileActionButton(
                            icon = Icons.Default.FitnessCenter,
                            label = "Train",
                            tint = DigiviceEmerald,
                            onClick = onTrain,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("train_button")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TactileActionButton(
                            icon = Icons.Default.CleaningServices,
                            label = if (partner.poopCount > 0) "Clean (${partner.poopCount})" else "Flush",
                            tint = if (partner.poopCount > 0) DigiviceAmber else Color(0xFF94A3B8),
                            onClick = onClean,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("clean_button")
                        )
                        TactileActionButton(
                            icon = if (partner.sleeping) Icons.Default.LightMode else Icons.Default.DarkMode,
                            label = if (partner.sleeping) "Wake Up" else "Lights Off",
                            tint = Color(0xFF818CF8),
                            onClick = onToggleSleep,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sleep_button")
                        )
                        if (partner.sick) {
                            TactileActionButton(
                                icon = Icons.Default.MedicalServices,
                                label = "Heal",
                                tint = DigiviceCrimson,
                                onClick = onHeal,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("heal_button")
                            )
                        } else {
                            TactileActionButton(
                                icon = Icons.Default.ThumbUp,
                                label = "Praise",
                                tint = Color(0xFFF472B6),
                                onClick = onPraise,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("praise_button")
                            )
                        }
                    }
                }
            }

            // Combat Attributes & Record Strip
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, Color(0xFF283548)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBadge(label = "STR", value = partner.strength.toString(), color = DigiviceAmber)
                    StatBadge(label = "AGI", value = partner.agility.toString(), color = DigiviceCyan)
                    StatBadge(label = "DEF", value = partner.defense.toString(), color = DigiviceEmerald)
                    StatBadge(label = "WINS", value = "${partner.wins}/${partner.battlesFought}", color = Color(0xFFF472B6))
                    StatBadge(label = "TRAIN", value = partner.trainingCount.toString(), color = Color(0xFFA78BFA))
                }
            }
        }
    }

    if (showRenameDialog) {
        var draft by remember(partner.nickname) { mutableStateOf(partner.nickname) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Partner") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 30) draft = it },
                    singleLine = true,
                    label = { Text("Nickname") },
                    modifier = Modifier.testTag("rename_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenamePartner(draft)
                        showRenameDialog = false
                    },
                    modifier = Modifier.testTag("confirm_rename_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEggDialog) {
        val freshEggs = remember { DigimonCatalog.allSpecies.filter { it.stage == DigimonStage.FRESH } }
        AlertDialog(
            onDismissRequest = { showEggDialog = false },
            title = { Text("Hatch a New Digi-Egg") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Start a fresh Digivolution line! Your lifetime Tamer stats and Digidex unlocks are preserved.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    freshEggs.forEach { egg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onHatchNewEgg(egg.id)
                                    showEggDialog = false
                                }
                                .testTag("hatch_${egg.id}_option")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PixelSpriteCanvas(
                                    species = egg,
                                    animState = SpriteAnimationState.HAPPY,
                                    classicLcdMode = false,
                                    modifier = Modifier.size(44.dp)
                                )
                                Column {
                                    Text(egg.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Leads to ${egg.evolutions.joinToString { DigimonCatalog.getById(it.targetSpeciesId).name }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEggDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun DigiviceLcdScreen(
    partner: LocalPartner,
    species: DigimonSpecies,
    stage: DigimonStage,
    animState: SpriteAnimationState,
    classicLcdMode: Boolean,
    statusBanner: String?,
    onRenameClick: () -> Unit
) {
    val lcdBgBrush = if (classicLcdMode) {
        val top = if (partner.sleeping) Color(0xFF4F6637) else LcdOliveLight
        val bot = if (partner.sleeping) Color(0xFF3E522A) else Color(0xFF83A25B)
        Brush.verticalGradient(listOf(top, bot))
    } else {
        val top = if (partner.sleeping) Color(0xFF091322) else ColorLcdTop
        val bot = if (partner.sleeping) Color(0xFF0E1D33) else ColorLcdBottom
        Brush.verticalGradient(listOf(top, bot))
    }
    val inkColor = if (classicLcdMode) LcdOliveDark else Color(0xFFF8FAFC)
    val subInkColor = if (classicLcdMode) Color(0xFF2D4524) else Color(0xFF94A3B8)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(238.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(lcdBgBrush)
            .border(4.dp, Color(0xFF0B101B), RoundedCornerShape(18.dp))
    ) {
        // Subtle 90s Dot-Matrix Grid Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 12f
            val gridAlpha = if (classicLcdMode) 0.08f else 0.06f
            val lineColor = if (classicLcdMode) Color(0xFF1A2914) else Color(0xFF38BDF8)
            var x = 0f
            while (x < size.width) {
                drawLine(lineColor.copy(alpha = gridAlpha), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(lineColor.copy(alpha = gridAlpha), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top LCD Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onRenameClick)
                ) {
                    Text(
                        text = partner.nickname.uppercase(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PixelFontFamily,
                            color = inkColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Rename Partner",
                        tint = subInkColor,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Text(
                    text = "LV.${partner.level} • ${stage.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PixelFontFamily,
                        color = inkColor
                    )
                )
            }

            // Center Sprite + Alert Indicators
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                PixelSpriteCanvas(
                    species = species,
                    animState = animState,
                    classicLcdMode = classicLcdMode,
                    modifier = Modifier.size(134.dp)
                )

                // Poop pixels on right side if uncleaned
                if (partner.poopCount > 0) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "POOP x${partner.poopCount}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PixelFontFamily,
                                color = if (classicLcdMode) LcdOliveDark else DigiviceAmber
                            )
                        )
                    }
                }

                if (partner.sick) {
                    Surface(
                        color = if (classicLcdMode) LcdOliveDark else DigiviceCrimson,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "SICK!",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PixelFontFamily,
                                color = if (classicLcdMode) LcdOliveLight else Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                this@Column.AnimatedVisibility(
                    visible = statusBanner != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Surface(
                        color = if (classicLcdMode) LcdOliveDark.copy(alpha = 0.9f) else Color(0xFF0F172A).copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = statusBanner ?: "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PixelFontFamily,
                                color = if (classicLcdMode) LcdOliveLight else DigiviceAmber
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Bottom LCD XP & Attribute Bar
            val neededXp = DigimonCatalog.xpForNextLevel(partner.level).coerceAtLeast(1)
            val xpFraction = (partner.xp.toFloat() / neededXp.toFloat()).coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${species.attribute.label.uppercase()} • ${species.type.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PixelFontFamily,
                            color = subInkColor
                        )
                    )
                    Text(
                        text = "XP ${partner.xp}/$neededXp",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PixelFontFamily,
                            color = inkColor
                        )
                    )
                }
                LinearProgressIndicator(
                    progress = { xpFraction },
                    color = if (classicLcdMode) LcdOliveDark else DigiviceCyan,
                    trackColor = if (classicLcdMode) Color(0xFF74914E) else Color(0xFF1E293B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }
}

@Composable
private fun VitalsGrid(partner: LocalPartner, fitnessScore: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VitalMeter("HUNGER", partner.hunger, DigiviceAmber, Modifier.weight(1f))
            VitalMeter("HAPPY", partner.happiness, Color(0xFFF472B6), Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VitalMeter("ENERGY", partner.energy, DigiviceCyan, Modifier.weight(1f))
            VitalMeter("DISCIPLINE", partner.discipline, DigiviceEmerald, Modifier.weight(1f))
        }
        VitalMeter(
            label = "FITNESS (STEPS)",
            value = fitnessScore,
            color = DigiviceEmerald,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StepFitnessSyncCard(
    stepFitness: LocalStepFitness?,
    diagnostic: StepSyncDiagnostic?,
    isSyncingSteps: Boolean,
    onSyncSteps: () -> Unit,
    onRequestDeviceSensor: () -> Unit,
    onOpenHealthConnect: () -> Unit
) {
    val todaySteps = stepFitness?.todaySteps ?: 0L
    val dailyGoal = stepFitness?.dailyGoalSteps ?: StepFitnessManager.DEFAULT_DAILY_GOAL_STEPS
    val fitnessScore = stepFitness?.fitnessScore ?: 0
    val progress = (todaySteps.toFloat() / dailyGoal.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    val sourceText = when {
        stepFitness != null && stepFitness.stepSource.isNotBlank() -> stepFitness.stepSource
        diagnostic?.availability == HealthConnectAvailability.AVAILABLE && diagnostic.healthPermissionGranted ->
            if (diagnostic.samsungHealthInstalled) "Samsung Health / Health Connect" else "Health Connect Ready"
        diagnostic?.availability == HealthConnectAvailability.AVAILABLE ->
            "Connect Health Connect for Samsung Fit"
        diagnostic?.availability == HealthConnectAvailability.UPDATE_REQUIRED ->
            "Install Health Connect for Samsung Fit"
        diagnostic?.hasHardwareStepSensor == true && diagnostic.activityRecognitionGranted ->
            "Device Step Sensor Ready"
        else -> "Connect Step Counter"
    }

    val primaryButtonLabel = when {
        isSyncingSteps -> "Syncing..."
        diagnostic?.availability == HealthConnectAvailability.AVAILABLE && !diagnostic.healthPermissionGranted ->
            stringResource(R.string.connect_samsung_fit)
        diagnostic?.availability == HealthConnectAvailability.UPDATE_REQUIRED &&
            !(diagnostic.hasHardwareStepSensor && diagnostic.activityRecognitionGranted) ->
            stringResource(R.string.install_health_connect)
        else -> stringResource(R.string.sync_steps_now)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, DigiviceEmerald.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Watch,
                        contentDescription = "Samsung Fit Step Sync",
                        tint = DigiviceEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.fitness_card_title),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceEmerald
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DigiviceEmerald.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "FIT $fitnessScore%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceEmerald
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = null,
                        tint = DigiviceCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "%,d".format(todaySteps),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PixelFontFamily,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "/ %,d steps".format(dailyGoal),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = sourceText,
                    style = MaterialTheme.typography.labelSmall,
                    color = DigiviceCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                color = DigiviceEmerald,
                trackColor = Color(0xFF0F172A),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Text(
                text = "Every 250 steps: +1 AGI/DEF (+6 XP/100) • 1k steps: +2 STR, +5 Energy & +1 Train",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSyncSteps,
                    enabled = !isSyncingSteps,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DigiviceEmerald,
                        contentColor = Color(0xFF0F172A)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sync_fit_steps_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = primaryButtonLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (diagnostic?.hasHardwareStepSensor == true && !diagnostic.activityRecognitionGranted) {
                    OutlinedButton(
                        onClick = onRequestDeviceSensor,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DigiviceCyan.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DigiviceCyan),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("connect_device_sensor_button")
                    ) {
                        Text(
                            text = "Step Sensor",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                } else if (diagnostic?.availability == HealthConnectAvailability.UPDATE_REQUIRED &&
                    diagnostic.hasHardwareStepSensor &&
                    diagnostic.activityRecognitionGranted
                ) {
                    OutlinedButton(
                        onClick = onOpenHealthConnect,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DigiviceAmber.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DigiviceAmber),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_health_connect_button")
                    ) {
                        Text(
                            text = "Health Connect",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VitalMeter(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
            )
            Text(
                text = "$value%",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFF8FAFC),
                    fontWeight = FontWeight.Bold
                )
            )
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = if (value < 25) DigiviceCrimson else color,
            trackColor = Color(0xFF0F172A),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun EvolutionMilestoneCard(
    partner: LocalPartner,
    species: DigimonSpecies,
    readyEvolutions: List<EvolutionMilestone>,
    onTriggerEvolution: (EvolutionMilestone) -> Unit
) {
    if (species.evolutions.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, DigiviceAmber.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = DigiviceAmber)
                Column {
                    Text(
                        text = "APEX FORM REACHED",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceAmber
                        )
                    )
                    Text(
                        text = "${species.name} stands at the pinnacle of Digital Evolution.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (readyEvolutions.isNotEmpty()) Color(0xFF231B0E) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (readyEvolutions.isNotEmpty()) 2.dp else 1.dp,
            color = if (readyEvolutions.isNotEmpty()) DigiviceAmber else Color(0xFF283548)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = if (readyEvolutions.isNotEmpty()) DigiviceAmber else DigiviceCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (readyEvolutions.isNotEmpty()) "DIGIVOLUTION READY!" else "EVOLUTION MILESTONES",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PixelFontFamily,
                        color = if (readyEvolutions.isNotEmpty()) DigiviceAmber else DigiviceCyan
                    )
                )
            }

            species.evolutions.forEach { milestone ->
                val target = DigimonCatalog.getById(milestone.targetSpeciesId)
                val isReady = readyEvolutions.any { it.targetSpeciesId == milestone.targetSpeciesId }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "${target.name} (${target.stage.label})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (isReady) DigiviceAmber else MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = milestone.requirementSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isReady) {
                        Button(
                            onClick = { onTriggerEvolution(milestone) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DigiviceAmber,
                                contentColor = Color(0xFF0F172A)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("evolve_${target.id}_button")
                        ) {
                            Text(
                                text = "DIGIVOLVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PixelFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    } else {
                        Text(
                            text = "LV ${partner.level}/${milestone.minLevel}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = DigiviceCyan
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TactileActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, tint.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0xFF0F172A),
            contentColor = Color(0xFFF8FAFC)
        ),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        modifier = modifier.height(62.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}
