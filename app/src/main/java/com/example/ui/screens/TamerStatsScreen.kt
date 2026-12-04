package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DigimonCatalog
import com.example.model.TamerRank
import com.example.ui.theme.DigiviceAmber
import com.example.ui.theme.DigiviceCrimson
import com.example.ui.theme.DigiviceCyan
import com.example.ui.theme.DigiviceEmerald
import com.example.ui.theme.PixelFontFamily
import com.example.ui.viewmodel.DigiviceUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TamerStatsScreen(
    uiState: DigiviceUiState,
    onSyncNow: () -> Unit,
    onSyncSteps: () -> Unit,
    onOpenWatchCompanion: () -> Unit,
    onSignOut: () -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit = {},
    onTestSound: () -> Unit = {},
    onToggleNotifications: (Boolean) -> Unit = {},
    onTestNotification: () -> Unit = {}
) {
    val stats = uiState.stats ?: return
    val rank = TamerRank.fromRaw(stats.tamerRank)
    val winRate = if (stats.totalBattles > 0) {
        (stats.totalWins * 100) / stats.totalBattles
    } else 0

    val dateFormatter = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    val lastSyncText = if (stats.lastSyncedMillis > 0L) {
        dateFormatter.format(Date(stats.lastSyncedMillis))
    } else "Pending initial sync"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .testTag("tamer_stats_list"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF1E293B),
                    border = BorderStroke(2.dp, DigiviceCyan),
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
                                    text = "TAMER LICENSE",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = PixelFontFamily,
                                        color = DigiviceCyan
                                    )
                                )
                                Text(
                                    text = stats.displayName,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DigiviceAmber.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, DigiviceAmber)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = DigiviceAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = rank.title.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PixelFontFamily,
                                            color = DigiviceAmber
                                        )
                                    )
                                }
                            }
                        }

                        // Sync Status Row (Room + Cloud Firestore)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0F172A),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudDone,
                                        contentDescription = null,
                                        tint = DigiviceEmerald,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = uiState.syncMessage ?: "Cloud & Room DB Active",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = DigiviceEmerald
                                            )
                                        )
                                        Text(
                                            text = "Last Sync: $lastSyncText",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.Storage,
                                    contentDescription = "Local Room Database",
                                    tint = DigiviceCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !uiState.isSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DigiviceCyan,
                                    contentColor = Color(0xFF0F172A)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sync_cloud_button")
                            ) {
                                if (uiState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color(0xFF0F172A),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.size(8.dp))
                                Text("Sync Cloud", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, DigiviceCrimson.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DigiviceCrimson),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }

            // Sounds & Notifications Controls Card
            item {
                SoundsAndNotificationsCard(
                    soundEnabled = uiState.soundEffectsEnabled,
                    notificationsEnabled = uiState.notificationsEnabled,
                    onSetSoundEnabled = onSetSoundEnabled,
                    onTestSound = onTestSound,
                    onToggleNotifications = onToggleNotifications,
                    onTestNotification = onTestNotification
                )
            }

            // Local Room Lifetime Player Stats Grid
            item {
                Text(
                    text = "LIFETIME PLAYER STATS (LOCAL ROOM DB)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PixelFontFamily,
                        color = DigiviceAmber
                    )
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TamerStatTile("WINS", stats.totalWins.toString(), DigiviceEmerald, Modifier.weight(1f))
                        TamerStatTile("LOSSES", stats.totalLosses.toString(), DigiviceCrimson, Modifier.weight(1f))
                        TamerStatTile("WIN RATE", "$winRate%", DigiviceCyan, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TamerStatTile("MEALS FED", stats.totalMealsFed.toString(), DigiviceAmber, Modifier.weight(1f))
                        TamerStatTile("TRAININGS", stats.totalTrainings.toString(), Color(0xFFA78BFA), Modifier.weight(1f))
                        TamerStatTile("EVOLUTIONS", stats.totalEvolutions.toString(), Color(0xFFF472B6), Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val todaySteps = uiState.stepFitness?.todaySteps ?: 0L
                        val fitnessScore = uiState.stepFitness?.fitnessScore ?: 0
                        val lifetimeSteps = uiState.stepFitness?.totalLifetimeSteps ?: 0L
                        TamerStatTile("STEPS TODAY", "%,d".format(todaySteps), DigiviceCyan, Modifier.weight(1f))
                        TamerStatTile("FITNESS", "$fitnessScore%", DigiviceEmerald, Modifier.weight(1f))
                        TamerStatTile("TOTAL STEPS", "%,d".format(lifetimeSteps), DigiviceAmber, Modifier.weight(1f))
                    }
                    OutlinedButton(
                        onClick = onSyncSteps,
                        enabled = !uiState.isSyncingSteps,
                        border = BorderStroke(1.dp, DigiviceEmerald.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DigiviceEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tamer_sync_steps_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = if (uiState.isSyncingSteps) "Syncing Steps..." else "Sync Samsung Fit / Steps",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenWatchCompanion,
                        border = BorderStroke(1.dp, DigiviceCyan.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DigiviceCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tamer_watch_companion_button")
                    ) {
                        Icon(Icons.Default.Watch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "Watch Face Companion (${uiState.connectedWatches.size} Connected)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            item {
                Text(
                    text = "RECENT LINK BATTLES",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PixelFontFamily,
                        color = DigiviceCyan
                    ),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (uiState.battleLogs.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No link battles recorded yet. Challenge an opponent in the Battle tab!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.battleLogs, key = { it.id }) { log ->
                    val oppName = DigimonCatalog.getById(log.opponentSpeciesId).name
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (log.won) DigiviceEmerald.copy(alpha = 0.4f) else DigiviceCrimson.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${log.partnerName} vs $oppName",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Dealt ${log.damageDealt} DMG • Took ${log.damageTaken} DMG • +${log.xpGained} XP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (log.won) "WIN" else "LOSS",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PixelFontFamily,
                                    color = if (log.won) DigiviceEmerald else DigiviceCrimson
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TamerStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color(0xFF283548)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PixelFontFamily,
                    color = accent
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
            )
        }
    }
}

@Composable
private fun SoundsAndNotificationsCard(
    soundEnabled: Boolean,
    notificationsEnabled: Boolean,
    onSetSoundEnabled: (Boolean) -> Unit,
    onTestSound: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onTestNotification: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, DigiviceAmber.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.audio_alerts_title),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = PixelFontFamily,
                    color = DigiviceAmber
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Filled.VolumeUp
                        } else {
                            Icons.AutoMirrored.Filled.VolumeOff
                        },
                        contentDescription = stringResource(R.string.sound_effects_label),
                        tint = if (soundEnabled) DigiviceEmerald else Color(0xFF64748B),
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.sound_effects_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.sound_effects_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = onSetSoundEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF0F172A),
                        checkedTrackColor = DigiviceEmerald
                    ),
                    modifier = Modifier.testTag("sound_effects_switch")
                )
            }

            HorizontalDivider(color = Color(0xFF283548))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (notificationsEnabled) {
                            Icons.Default.NotificationsActive
                        } else {
                            Icons.Default.NotificationsOff
                        },
                        contentDescription = stringResource(R.string.notifications_label),
                        tint = if (notificationsEnabled) DigiviceCyan else Color(0xFF64748B),
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.notifications_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.notifications_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF0F172A),
                        checkedTrackColor = DigiviceCyan
                    ),
                    modifier = Modifier.testTag("notifications_enabled_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTestSound,
                    border = BorderStroke(1.dp, DigiviceEmerald.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DigiviceEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_sound_button")
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.test_sound_button),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                OutlinedButton(
                    onClick = onTestNotification,
                    border = BorderStroke(1.dp, DigiviceCyan.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DigiviceCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_notification_button")
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.test_notification_button),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
