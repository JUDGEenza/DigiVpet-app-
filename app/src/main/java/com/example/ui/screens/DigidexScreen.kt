package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LocalDigidexUnlock
import com.example.model.DigimonCatalog
import com.example.model.DigimonSpecies
import com.example.model.DigimonStage
import com.example.model.SpriteAnimationState
import com.example.ui.sprite.PixelSpriteCanvas
import com.example.ui.theme.ColorLcdBottom
import com.example.ui.theme.ColorLcdTop
import com.example.ui.theme.DigiviceAmber
import com.example.ui.theme.DigiviceCyan
import com.example.ui.theme.DigiviceEmerald
import com.example.ui.theme.LcdOliveLight
import com.example.ui.theme.PixelFontFamily
import com.example.ui.viewmodel.DigiviceUiState

@Composable
fun DigidexScreen(
    uiState: DigiviceUiState
) {
    var selectedStage by remember { mutableStateOf<DigimonStage?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedSpecies by remember { mutableStateOf<DigimonSpecies?>(null) }

    val filteredSpecies = remember(selectedStage, searchQuery) {
        DigimonCatalog.allSpecies.filter { sp ->
            val stageMatches = selectedStage == null || sp.stage == selectedStage
            val queryMatches = searchQuery.isBlank() ||
                sp.name.contains(searchQuery, ignoreCase = true) ||
                sp.type.contains(searchQuery, ignoreCase = true) ||
                sp.attribute.label.contains(searchQuery, ignoreCase = true)
            stageMatches && queryMatches
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DIGITAL ENCYCLOPEDIA",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceCyan
                        )
                    )
                    Text(
                        text = "${uiState.unlocks.size} / ${DigimonCatalog.allSpecies.size} Digimon Raised",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search name, type, or attribute...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("digidex_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStage == null,
                    onClick = { selectedStage = null },
                    label = { Text("All (${DigimonCatalog.allSpecies.size})") }
                )
                DigimonStage.entries.forEach { stage ->
                    FilterChip(
                        selected = selectedStage == stage,
                        onClick = { selectedStage = stage },
                        label = { Text(stage.label) }
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredSpecies, key = { it.id }) { species ->
                    val unlock = uiState.unlocks[species.id]
                    DigidexRowCard(
                        species = species,
                        unlock = unlock,
                        classicLcdMode = uiState.classicLcdMode,
                        onClick = { inspectedSpecies = species }
                    )
                }
            }
        }
    }

    inspectedSpecies?.let { species ->
        BackHandler { inspectedSpecies = null }
        DigimonBioDialog(
            species = species,
            unlock = uiState.unlocks[species.id],
            classicLcdMode = uiState.classicLcdMode,
            onNavigateSpecies = { targetId ->
                inspectedSpecies = DigimonCatalog.getById(targetId)
            },
            onDismiss = { inspectedSpecies = null }
        )
    }
}

@Composable
private fun DigidexRowCard(
    species: DigimonSpecies,
    unlock: LocalDigidexUnlock?,
    classicLcdMode: Boolean,
    onClick: () -> Unit
) {
    val isUnlocked = unlock != null
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isUnlocked) DigiviceAmber.copy(alpha = 0.5f) else Color(0xFF283548)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("digidex_card_${species.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (classicLcdMode) LcdOliveLight else ColorLcdTop)
                    .border(2.dp, Color(0xFF0F172A), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                PixelSpriteCanvas(
                    species = species,
                    animState = SpriteAnimationState.IDLE,
                    classicLcdMode = classicLcdMode,
                    modifier = Modifier.size(54.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = species.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (isUnlocked) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Raised",
                            tint = DigiviceEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${species.stage.label} • ${species.attribute.label} • ${species.type}",
                    style = MaterialTheme.typography.labelMedium,
                    color = DigiviceCyan
                )
                Text(
                    text = species.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DigimonBioDialog(
    species: DigimonSpecies,
    unlock: LocalDigidexUnlock?,
    classicLcdMode: Boolean,
    onNavigateSpecies: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF141C2E),
            border = BorderStroke(2.dp, DigiviceAmber),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = species.stage.label.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PixelFontFamily,
                                color = DigiviceAmber
                            )
                        )
                        Text(
                            text = species.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_bio_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Bio")
                    }
                }

                // Animated Sprite Display Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (classicLcdMode) Brush.verticalGradient(listOf(LcdOliveLight, Color(0xFF83A25B)))
                            else Brush.verticalGradient(listOf(ColorLcdTop, ColorLcdBottom))
                        )
                        .border(3.dp, Color(0xFF0B101B), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelSpriteCanvas(
                        species = species,
                        animState = SpriteAnimationState.HAPPY,
                        classicLcdMode = classicLcdMode,
                        modifier = Modifier.size(120.dp)
                    )
                }

                // Metadata chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill("TYPE", species.type, DigiviceCyan, Modifier.weight(1f))
                    InfoPill("ATTR", species.attribute.label, DigiviceAmber, Modifier.weight(1f))
                    InfoPill(
                        "STATUS",
                        if (unlock != null) "LV.${unlock.bestLevel}" else "UNRAISED",
                        if (unlock != null) DigiviceEmerald else Color(0xFF94A3B8),
                        Modifier.weight(1f)
                    )
                }

                // Bio Section
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0F172A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "DIGIMON PROFILE",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PixelFontFamily,
                                color = DigiviceCyan
                            )
                        )
                        Text(
                            text = species.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }

                // Signature Move & Base Stats
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0F172A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SIGNATURE ATTACK: ${species.signatureMove.uppercase()}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PixelFontFamily,
                                color = DigiviceAmber
                            )
                        )
                        Text(
                            text = species.signatureMoveDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("BASE STR: ${species.baseStrength}", style = MaterialTheme.typography.labelMedium)
                            Text("BASE AGI: ${species.baseAgility}", style = MaterialTheme.typography.labelMedium)
                            Text("BASE DEF: ${species.baseDefense}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Evolution Lineage
                if (species.preEvolutions.isNotEmpty() || species.evolutions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0F172A),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "DIGIVOLUTION LINEAGE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = PixelFontFamily,
                                    color = DigiviceEmerald
                                )
                            )
                            if (species.preEvolutions.isNotEmpty()) {
                                Text(
                                    text = "Evolves From:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    species.preEvolutions.forEach { preId ->
                                        val pre = DigimonCatalog.getById(preId)
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF1E293B),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onNavigateSpecies(pre.id) }
                                        ) {
                                            Text(
                                                text = pre.name,
                                                style = MaterialTheme.typography.labelMedium.copy(color = DigiviceCyan),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (species.evolutions.isNotEmpty()) {
                                Text(
                                    text = "Evolves Into (Milestones):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                species.evolutions.forEach { evo ->
                                    val next = DigimonCatalog.getById(evo.targetSpeciesId)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onNavigateSpecies(next.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${next.name} (${next.stage.label})",
                                                    style = MaterialTheme.typography.titleSmall.copy(color = DigiviceAmber)
                                                )
                                                Text(
                                                    text = evo.requirementSummary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFFCBD5E1)
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "View ${next.name}",
                                                tint = DigiviceAmber,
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
        }
    }
}

@Composable
private fun InfoPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0F172A),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accent,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
