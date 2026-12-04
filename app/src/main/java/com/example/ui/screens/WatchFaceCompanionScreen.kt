package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalPartner
import com.example.model.DigimonCatalog
import com.example.model.DigimonStage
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
import com.example.wear.WearWatchFaceTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WatchFaceCompanionScreen(
    uiState: DigiviceUiState,
    onSelectTheme: (WearWatchFaceTheme) -> Unit,
    onToggleStepRing: () -> Unit,
    onSyncWatchNow: () -> Unit,
    onRefreshWatches: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val partner = uiState.partner ?: return
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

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
            // Top Bar with Back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("close_watch_companion_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Digivice"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WEAR OS WATCH FACE COMPANION",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceCyan
                        )
                    )
                    Text(
                        text = "Live Dial Preview & Wrist Sync",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Interactive Circular Wear OS Watch Dial Preview
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DigiviceSurfaceVariant,
                border = BorderStroke(1.dp, DigiviceCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularWatchFacePreview(
                        partner = partner,
                        uiState = uiState,
                        nowMillis = nowMillis
                    )

                    Text(
                        text = "Interactive Watch Face Format (WFF) Preview • ${uiState.watchFaceTheme.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DigiviceMuted
                    )
                }
            }

            // Watch Dial Customization
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DigiviceSurface,
                border = BorderStroke(1.dp, DigiviceSurfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "WATCH DIAL STYLE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceAmber
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WearWatchFaceTheme.entries.forEach { theme ->
                            FilterChip(
                                selected = uiState.watchFaceTheme == theme,
                                onClick = { onSelectTheme(theme) },
                                label = {
                                    Text(
                                        text = theme.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("watch_theme_${theme.id}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Outer Step & Fitness Ring",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Display daily Fitness % and Energy complication arcs on the watch dial.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DigiviceMuted
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = uiState.showStepRingOnWatch,
                            onCheckedChange = { onToggleStepRing() },
                            modifier = Modifier.testTag("watch_step_ring_switch")
                        )
                    }
                }
            }

            // Connected Wear OS Watch Status & Data Layer Sync
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DigiviceSurface,
                border = BorderStroke(1.dp, DigiviceEmerald.copy(alpha = 0.45f)),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Watch,
                                contentDescription = "Paired Wear OS Watch",
                                tint = DigiviceEmerald
                            )
                            Text(
                                text = "WEARABLE DATA LAYER SYNC",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = PixelFontFamily,
                                    color = DigiviceEmerald
                                )
                            )
                        }
                        IconButton(
                            onClick = onRefreshWatches,
                            modifier = Modifier.testTag("refresh_watches_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Scan Connected Watches",
                                tint = DigiviceCyan
                            )
                        }
                    }

                    if (uiState.connectedWatches.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DigiviceBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "No Wear OS Watch Connected",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DigiviceOnDark
                                )
                                Text(
                                    text = "Install the companion Wear OS module (:wear) and DigiVPet Watch Face (:watchface) on your Galaxy Watch or Wear OS smartwatch. Changes sync automatically via Wearable DataClient.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DigiviceMuted
                                )
                            }
                        }
                    } else {
                        uiState.connectedWatches.forEach { watch ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DigiviceBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BluetoothConnected,
                                        contentDescription = null,
                                        tint = DigiviceEmerald
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = watch.displayName,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = if (watch.isNearby) "Connected nearby via Bluetooth" else "Synced via Cloud Node",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DigiviceCyan
                                        )
                                    }
                                }
                            }
                        }
                    }

                    uiState.watchSyncStatus?.let { status ->
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = DigiviceAmber
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSyncWatchNow,
                            enabled = !uiState.isSyncingWatch,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DigiviceCyan,
                                contentColor = DigiviceBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sync_watch_face_button")
                        ) {
                            if (uiState.isSyncingWatch) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = DigiviceBg,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Sync to Watch Face",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularWatchFacePreview(
    partner: LocalPartner,
    uiState: DigiviceUiState,
    nowMillis: Long
) {
    val species = DigimonCatalog.getById(partner.speciesId)
    val stage = DigimonStage.fromRaw(partner.stage)
    val fitness = uiState.stepFitness?.fitnessScore ?: 0
    val steps = uiState.stepFitness?.todaySteps ?: 0L

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val secFormat = remember { SimpleDateFormat("ss", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }
    val dateObj = remember(nowMillis) { Date(nowMillis) }

    val primaryAccent = when (uiState.watchFaceTheme) {
        WearWatchFaceTheme.OLIVE_LCD -> LcdOliveLight
        WearWatchFaceTheme.CYBER_CYAN -> DigiviceCyan
        WearWatchFaceTheme.CREST_AMBER -> DigiviceAmber
    }
    val secondaryAccent = when (uiState.watchFaceTheme) {
        WearWatchFaceTheme.OLIVE_LCD -> DigiviceEmerald
        WearWatchFaceTheme.CYBER_CYAN -> Color(0xFF38BDF8)
        WearWatchFaceTheme.CREST_AMBER -> Color(0xFFFCD34D)
    }
    val classicLcd = uiState.watchFaceTheme == WearWatchFaceTheme.OLIVE_LCD

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(276.dp)
    ) {
        // Metallic Watch Crown on Right Edge
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(width = 14.dp, height = 34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF475569))
                .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(6.dp))
        )

        // Outer Smartwatch Bezel
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(260.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A0F1A))
                .border(6.dp, Color(0xFF334155), CircleShape)
        ) {
            // Complication Arc Gauges
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val strokeWidth = 10.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                // Subtle bezel tick dots
                for (i in 0 until 12) {
                    val angleRad = Math.toRadians((i * 30).toDouble())
                    val r = size.minDimension / 2f - 2.dp.toPx()
                    val cx = size.width / 2f + (r * kotlin.math.cos(angleRad)).toFloat()
                    val cy = size.height / 2f + (r * kotlin.math.sin(angleRad)).toFloat()
                    drawCircle(
                        color = primaryAccent.copy(alpha = 0.28f),
                        radius = 2.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }

                if (uiState.showStepRingOnWatch) {
                    // Left arc: Fitness %
                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = 125f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = DigiviceEmerald,
                        startAngle = 125f,
                        sweepAngle = 110f * (fitness / 100f).coerceIn(0.04f, 1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Right arc: Energy %
                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = -55f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primaryAccent,
                        startAngle = -55f,
                        sweepAngle = 110f * (partner.energy / 100f).coerceIn(0.04f, 1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Watch Dial Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 34.dp, vertical = 22.dp)
            ) {
                Text(
                    text = dateFormat.format(dateObj).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PixelFontFamily,
                        color = secondaryAccent,
                        fontSize = 10.sp
                    )
                )

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeFormat.format(dateObj),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceOnDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = secFormat.format(dateObj),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PixelFontFamily,
                            color = primaryAccent
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // Mini Recessed LCD Window on Watch Dial
                Box(
                    modifier = Modifier
                        .size(width = 110.dp, height = 74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (classicLcd) LcdOliveLight else ColorLcdTop)
                        .border(2.dp, primaryAccent.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelSpriteCanvas(
                        species = species,
                        animState = uiState.spriteAnim,
                        classicLcdMode = classicLcd,
                        modifier = Modifier.size(58.dp)
                    )
                }

                Text(
                    text = "${partner.nickname.uppercase()} • LV.${partner.level}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PixelFontFamily,
                        color = primaryAccent,
                        fontSize = 10.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val stepsText = "%,d".format(steps)
                Text(
                    text = "FIT $fitness% • $stepsText STP • ${stage.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = DigiviceMuted,
                        fontSize = 9.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
