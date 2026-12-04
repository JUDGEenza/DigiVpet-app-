package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.DigimonCatalog
import com.example.model.DigimonSpecies
import com.example.model.DigimonStage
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
import com.example.ui.viewmodel.BattleArenaState
import com.example.ui.viewmodel.DigiviceUiState

@Composable
fun BattleArenaScreen(
    uiState: DigiviceUiState,
    onStartBattle: (DigimonSpecies) -> Unit,
    onCloseBattle: () -> Unit
) {
    val partner = uiState.partner ?: return
    val partnerSpecies = DigimonCatalog.getById(partner.speciesId)
    val partnerStage = DigimonStage.fromRaw(partner.stage)
    val opponents = remember(partnerStage, partner.speciesId) {
        DigimonCatalog.getOpponentsForStage(partnerStage)
            .filter { it.id != partner.speciesId }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        if (uiState.battleArena.isInBattle) {
            ActiveBattleView(
                partnerName = partner.nickname,
                partnerSpecies = partnerSpecies,
                arena = uiState.battleArena,
                classicLcdMode = uiState.classicLcdMode,
                onCloseBattle = onCloseBattle
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF1E293B),
                        border = BorderStroke(2.dp, DigiviceAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "DIGITAL LINK ARENA",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PixelFontFamily,
                                            color = DigiviceAmber
                                        )
                                    )
                                    Text(
                                        text = "${partner.nickname} • Lv.${partner.level} (${partnerSpecies.attribute.label})",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "Energy: ${partner.energy}% • Special: ${partnerSpecies.signatureMove}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                PixelSpriteCanvas(
                                    species = partnerSpecies,
                                    animState = SpriteAnimationState.IDLE,
                                    classicLcdMode = false,
                                    modifier = Modifier.size(60.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    opponents.randomOrNull()?.let(onStartBattle)
                                },
                                enabled = !partner.sleeping && partner.energy >= 10 && opponents.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DigiviceAmber,
                                    contentColor = Color(0xFF0F172A)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quick_battle_button")
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null)
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = if (partner.sleeping) "WAKE PARTNER FIRST" else if (partner.energy < 10) "LOW ENERGY (NEED 10%)" else "QUICK LINK BATTLE",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = PixelFontFamily
                                    )
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "CHOOSE CHALLENGER (${partnerStage.label.uppercase()} TIER)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceCyan
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(opponents, key = { it.id }) { opponent ->
                    val mult = partnerSpecies.attribute.multiplierAgainst(opponent.attribute)
                    val matchTag = when {
                        mult > 1.05f -> "ADVANTAGE +25%"
                        mult < 0.95f -> "DISADVANTAGE"
                        else -> "EVEN MATCH"
                    }
                    val matchColor = when {
                        mult > 1.05f -> DigiviceEmerald
                        mult < 0.95f -> DigiviceCrimson
                        else -> DigiviceCyan
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Color(0xFF283548)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PixelSpriteCanvas(
                                species = opponent,
                                animState = SpriteAnimationState.IDLE,
                                classicLcdMode = false,
                                modifier = Modifier.size(56.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opponent.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${opponent.stage.label} • ${opponent.attribute.label} • ${opponent.signatureMove}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = matchTag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = matchColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Button(
                                onClick = { onStartBattle(opponent) },
                                enabled = !partner.sleeping && partner.energy >= 10,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DigiviceCyan,
                                    contentColor = Color(0xFF0F172A)
                                ),
                                modifier = Modifier.testTag("battle_${opponent.id}_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SportsMma,
                                    contentDescription = "Battle ${opponent.name}",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveBattleView(
    partnerName: String,
    partnerSpecies: DigimonSpecies,
    arena: BattleArenaState,
    classicLcdMode: Boolean,
    onCloseBattle: () -> Unit
) {
    val opponent = arena.opponent ?: return
    val sim = arena.simulation ?: return

    val lcdBrush = if (classicLcdMode) {
        Brush.verticalGradient(listOf(LcdOliveLight, Color(0xFF83A25B)))
    } else {
        Brush.verticalGradient(listOf(ColorLcdTop, ColorLcdBottom))
    }
    val ink = if (classicLcdMode) LcdOliveDark else Color(0xFFF8FAFC)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1E293B),
            border = BorderStroke(3.dp, DigiviceAmber),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "LINK BATTLE IN PROGRESS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PixelFontFamily,
                        color = DigiviceAmber
                    )
                )

                // HP Bars Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HpBarColumn(
                        name = partnerName,
                        hp = arena.playerHp,
                        maxHp = sim.playerMaxHp,
                        barColor = DigiviceEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    HpBarColumn(
                        name = opponent.name,
                        hp = arena.opponentHp,
                        maxHp = sim.opponentMaxHp,
                        barColor = DigiviceCrimson,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Dual-Fighter LCD Arena
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(lcdBrush)
                        .border(4.dp, Color(0xFF0B101B), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelSpriteCanvas(
                            species = partnerSpecies,
                            animState = arena.playerAnim,
                            classicLcdMode = classicLcdMode,
                            flipped = false,
                            modifier = Modifier.size(116.dp)
                        )
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PixelFontFamily,
                                color = ink
                            )
                        )
                        PixelSpriteCanvas(
                            species = opponent,
                            animState = arena.opponentAnim,
                            classicLcdMode = classicLcdMode,
                            flipped = true,
                            modifier = Modifier.size(116.dp)
                        )
                    }
                }

                // Combat Feed Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0F172A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = arena.latestTurnText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PixelFontFamily,
                            color = if (arena.isFinished && sim.playerWon) DigiviceEmerald else DigiviceAmber
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                if (arena.isFinished) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("DMG DEALT: ${sim.totalDamageDealt}", style = MaterialTheme.typography.labelMedium)
                        Text("DMG TAKEN: ${sim.totalDamageTaken}", style = MaterialTheme.typography.labelMedium)
                        Text("XP: +${sim.xpGained}", style = MaterialTheme.typography.labelMedium.copy(color = DigiviceCyan))
                    }
                    Button(
                        onClick = onCloseBattle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DigiviceAmber,
                            contentColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("finish_battle_button")
                    ) {
                        Text(
                            text = "RETURN TO DIGIVICE",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = PixelFontFamily)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HpBarColumn(
    name: String,
    hp: Int,
    maxHp: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            Text("$hp/$maxHp", style = MaterialTheme.typography.labelSmall)
        }
        LinearProgressIndicator(
            progress = { (hp.toFloat() / maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            color = barColor,
            trackColor = Color(0xFF0F172A),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}
