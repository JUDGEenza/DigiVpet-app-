package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.LocalPartner
import com.example.model.DigimonCatalog
import com.example.model.DigimonShowLoreCatalog
import com.example.model.DigimonSpecies
import com.example.model.DigimonStage
import com.example.model.EvolutionMilestone
import com.example.model.SpriteAnimationState
import com.example.ui.sprite.PixelSpriteCanvas
import com.example.ui.theme.ColorLcdTop
import com.example.ui.theme.DigiviceAmber
import com.example.ui.theme.DigiviceBg
import com.example.ui.theme.DigiviceCyan
import com.example.ui.theme.DigiviceEmerald
import com.example.ui.theme.DigiviceMuted
import com.example.ui.theme.DigiviceOnDark
import com.example.ui.theme.DigiviceSurface
import com.example.ui.theme.DigiviceSurfaceVariant
import com.example.ui.theme.LcdOliveLight
import com.example.ui.theme.PixelFontFamily
import com.example.ui.viewmodel.DigiviceUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerBioScreen(
    uiState: DigiviceUiState,
    onRetryShowBio: () -> Unit,
    onTriggerEvolution: (EvolutionMilestone) -> Unit
) {
    val partner = uiState.partner ?: return
    val species = DigimonCatalog.getById(partner.speciesId)
    val stage = DigimonStage.fromRaw(partner.stage)
    val showLore = remember(species.id) { DigimonShowLoreCatalog.getFor(species.id) }
    val showBio = uiState.currentShowBio?.takeIf { it.speciesId == species.id }
    val speciesPrimary = Color(species.primaryHex)
    val speciesAccent = Color(species.accentHex)
    var imageReloadNonce by remember(species.id) { mutableIntStateOf(0) }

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
            // Header Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.bio_page_title),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceAmber
                        )
                    )
                    Text(
                        text = if (partner.nickname.equals(species.name, ignoreCase = true)) {
                            species.name
                        } else {
                            "${partner.nickname} (${species.name})"
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = speciesPrimary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, speciesAccent.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "LV.${partner.level} ${stage.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceOnDark
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Hero Cartoon / Anime Show Artwork Card with Overlapping 90s Pixel Badge
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DigiviceSurfaceVariant,
                border = BorderStroke(2.dp, speciesAccent.copy(alpha = 0.65f)),
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = stringResource(R.string.show_artwork_label),
                                tint = DigiviceCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.show_artwork_label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PixelFontFamily,
                                    color = DigiviceCyan
                                )
                            )
                        }
                        if (!showBio?.releaseYear.isNullOrBlank()) {
                            Text(
                                text = "DEBUT ${showBio.releaseYear}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PixelFontFamily,
                                    color = DigiviceAmber
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(256.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        speciesPrimary.copy(alpha = 0.38f),
                                        DigiviceBg
                                    )
                                )
                            )
                            .border(2.dp, DigiviceBg, RoundedCornerShape(18.dp))
                    ) {
                        // Subtle retro cyber-grid lines behind artwork
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val spacing = 26f
                            var x = 0f
                            while (x < size.width) {
                                drawLine(
                                    color = speciesAccent.copy(alpha = 0.08f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1f
                                )
                                x += spacing
                            }
                            var y = 0f
                            while (y < size.height) {
                                drawLine(
                                    color = speciesAccent.copy(alpha = 0.08f),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1f
                                )
                                y += spacing
                            }
                        }

                        val artworkUrl = showBio?.artworkUrl
                            ?: "https://digi-api.com/images/digimon/w/${species.name}.png"
                        val request = ImageRequest.Builder(LocalContext.current)
                            .data(artworkUrl)
                            .setParameter("retry_nonce", imageReloadNonce)
                            .crossfade(true)
                            .build()

                        SubcomposeAsyncImage(
                            model = request,
                            contentDescription = "${species.name} anime artwork",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp)
                                .testTag("bio_show_artwork_image"),
                            loading = {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = DigiviceCyan)
                                }
                            },
                            error = {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    PixelSpriteCanvas(
                                        species = species,
                                        animState = SpriteAnimationState.HAPPY,
                                        classicLcdMode = false,
                                        modifier = Modifier.size(120.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            imageReloadNonce++
                                            onRetryShowBio()
                                        },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("retry_bio_image_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(stringResource(R.string.retry_artwork))
                                    }
                                }
                            }
                        )

                        // Corner overlapping 90s LCD Sprite Thumbnail
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (uiState.classicLcdMode) LcdOliveLight else ColorLcdTop)
                                .border(2.dp, DigiviceBg, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSpriteCanvas(
                                species = species,
                                animState = uiState.spriteAnim,
                                classicLcdMode = uiState.classicLcdMode,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }

                    // Core classification chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BioStatChip("STAGE", stage.label, DigiviceAmber, Modifier.weight(1f))
                        BioStatChip("ATTR", species.attribute.label, DigiviceCyan, Modifier.weight(1f))
                        BioStatChip("TYPE", species.type, DigiviceEmerald, Modifier.weight(1f))
                    }
                }
            }

            // Cartoon / Anime Appearance & Lore Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DigiviceSurface,
                border = BorderStroke(1.dp, DigiviceCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ANIMATED SERIES PROFILE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceCyan
                        )
                    )
                    Text(
                        text = showLore.animeSeries,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DigiviceOnDark
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DigiviceBg
                    ) {
                        Text(
                            text = showLore.partnerOrRole,
                            style = MaterialTheme.typography.labelMedium.copy(color = DigiviceAmber),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = showLore.showSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DigiviceOnDark.copy(alpha = 0.9f)
                    )
                }
            }

            // Official Digital Monster Biography (Reference Book + Local Profile)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DigiviceSurface,
                border = BorderStroke(1.dp, speciesAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DIGIMON BIOGRAPHY",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PixelFontFamily,
                                color = DigiviceAmber
                            )
                        )
                        if (uiState.isLoadingShowBio) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = DigiviceCyan,
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    Text(
                        text = species.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DigiviceOnDark
                    )

                    val apiDesc = showBio?.referenceDescription
                    if (!apiDesc.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DigiviceBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "REFERENCE BOOK ENTRY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PixelFontFamily,
                                        color = DigiviceEmerald
                                    )
                                )
                                Text(
                                    text = apiDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DigiviceMuted
                                )
                            }
                        }
                    }

                    val fields = showBio?.fields.orEmpty()
                    if (fields.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            fields.forEach { fieldName ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DigiviceSurfaceVariant,
                                    border = BorderStroke(1.dp, DigiviceCyan.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = fieldName,
                                        style = MaterialTheme.typography.labelSmall.copy(color = DigiviceCyan),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Signature Attack & Live Partner Combat Record
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DigiviceSurface,
                border = BorderStroke(1.dp, DigiviceAmber.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = DigiviceAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "SIGNATURE MOVE: ${species.signatureMove.uppercase()}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PixelFontFamily,
                                color = DigiviceAmber
                            )
                        )
                    }
                    Text(
                        text = species.signatureMoveDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DigiviceOnDark.copy(alpha = 0.9f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BioStatChip("STR", partner.strength.toString(), DigiviceAmber, Modifier.weight(1f))
                        BioStatChip("AGI", partner.agility.toString(), DigiviceCyan, Modifier.weight(1f))
                        BioStatChip("DEF", partner.defense.toString(), DigiviceEmerald, Modifier.weight(1f))
                        BioStatChip("FIT", "${uiState.stepFitness?.fitnessScore ?: 0}%", DigiviceEmerald, Modifier.weight(1f))
                    }
                }
            }

            // Evolution Lineage & Milestones for Current Digimon
            if (species.preEvolutions.isNotEmpty() || species.evolutions.isNotEmpty()) {
                EvolutionLineageCard(
                    partner = partner,
                    species = species,
                    readyEvolutions = uiState.readyEvolutions,
                    onTriggerEvolution = onTriggerEvolution
                )
            }
        }
    }
}

@Composable
private fun EvolutionLineageCard(
    partner: LocalPartner,
    species: DigimonSpecies,
    readyEvolutions: List<EvolutionMilestone>,
    onTriggerEvolution: (EvolutionMilestone) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DigiviceSurface,
        border = BorderStroke(1.dp, DigiviceEmerald.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = DigiviceEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "EVOLUTION LINEAGE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PixelFontFamily,
                        color = DigiviceEmerald
                    )
                )
            }

            if (species.preEvolutions.isNotEmpty()) {
                val prevNames = species.preEvolutions.joinToString(", ") { DigimonCatalog.getById(it).name }
                Text(
                    text = "Digivolved From: $prevNames",
                    style = MaterialTheme.typography.bodySmall,
                    color = DigiviceCyan
                )
            }

            species.evolutions.forEach { milestone ->
                val target = DigimonCatalog.getById(milestone.targetSpeciesId)
                val isReady = readyEvolutions.any { it.targetSpeciesId == milestone.targetSpeciesId }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DigiviceBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${target.name} (${target.stage.label})",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (isReady) DigiviceAmber else DigiviceOnDark
                                    )
                                )
                                if (isReady) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Ready to Digivolve",
                                        tint = DigiviceEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = milestone.requirementSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = DigiviceMuted
                            )
                        }
                        if (isReady) {
                            Button(
                                onClick = { onTriggerEvolution(milestone) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DigiviceAmber,
                                    contentColor = DigiviceBg
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("bio_evolve_${target.id}_button")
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
                                style = MaterialTheme.typography.labelMedium.copy(color = DigiviceCyan)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BioStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DigiviceBg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = DigiviceMuted)
            )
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
