package com.example.wear

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.GoogleApi
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class WearDigiviceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WearDigiviceCompanionScreen()
            }
        }
    }
}

@Composable
private fun WearDigiviceCompanionScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snapshot by WearPartnerStore.observe(context).collectAsState()
    val partner = snapshot ?: WearPartnerSnapshot()
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)

    var statusNote by remember { mutableStateOf<String?>(null) }

    val spriteBitmap = remember(partner.spriteRevision, partner.updatedAtMillis) {
        runCatching { WearPartnerStore.loadSpriteBitmap(context)?.asImageBitmap() }.getOrNull()
    }

    // Listen to DataClient while foregrounded if Play Services Wearable API is available
    DisposableEffect(context) {
        var registeredClient: DataClient? = null
        var listener: DataClient.OnDataChangedListener? = null
        val job = scope.launch(Dispatchers.IO) {
            val dataClient = runCatching { Wearable.getDataClient(context) }.getOrNull() ?: return@launch
            if (!isWearApiAvailable(dataClient)) return@launch
            val l = DataClient.OnDataChangedListener { events ->
                val svc = WearDataListenerService()
                for (event in events) {
                    if (event.type == DataEvent.TYPE_CHANGED &&
                        event.dataItem.uri.path == WearDataListenerService.PATH_PARTNER_STATE
                    ) {
                        runCatching { svc.processPartnerDataItem(context.applicationContext, event.dataItem) }
                    }
                }
            }
            runCatching {
                dataClient.addListener(l)
                registeredClient = dataClient
                listener = l
            }
        }
        onDispose {
            job.cancel()
            val c = registeredClient
            val l = listener
            if (c != null && l != null) {
                runCatching { c.removeListener(l) }
            }
        }
    }

    LaunchedEffect(Unit) {
        sendWearMessage(context, "/digivpet/request_sync", "SYNC")
    }

    val (lcdBg, lcdInk, lcdAccent) = when (partner.themeId) {
        "cyber_cyan" -> Triple(Color(0xFF0A1624), Color(0xFF22D3EE), Color(0xFF38BDF8))
        "crest_amber" -> Triple(Color(0xFF1F160A), Color(0xFFFCD34D), Color(0xFFF59E0B))
        else -> Triple(Color(0xFF172213), Color(0xFF9BBC6F), Color(0xFFC5DF9B))
    }

    Scaffold(
        timeText = { TimeText() },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF090D14)),
            state = listState,
            autoCentering = AutoCenteringParams(itemIndex = 0),
            contentPadding = PaddingValues(top = 28.dp, bottom = 36.dp, start = 8.dp, end = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .background(lcdBg, RoundedCornerShape(14.dp))
                        .border(1.dp, lcdInk.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                        .testTag("wear_partner_card"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${partner.nickname} • LV.${partner.level}",
                        color = lcdAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (partner.evolutionReady) "EVOLUTION READY" else partner.stage,
                        color = lcdInk.copy(alpha = 0.85f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (spriteBitmap != null) {
                            Image(
                                bitmap = spriteBitmap,
                                contentDescription = partner.nickname,
                                modifier = Modifier.size(60.dp),
                                filterQuality = FilterQuality.None
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.ic_digimon_complication),
                                contentDescription = partner.nickname,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WearStatText("HNG ${partner.hunger}", lcdInk)
                        WearStatText("NRG ${partner.energy}", lcdInk)
                        WearStatText("FIT ${partner.fitnessScore}", lcdAccent)
                    }
                    if (partner.todaySteps > 0L) {
                        Text(
                            text = "${partner.todaySteps} steps synced",
                            color = lcdInk.copy(alpha = 0.8f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            if (statusNote != null) {
                item {
                    Text(
                        text = statusNote.orEmpty(),
                        color = lcdAccent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .testTag("wear_status_note")
                    )
                }
            }

            item {
                WearActionChip(
                    label = "Feed Snack",
                    tag = "wear_feed_chip",
                    accentColor = lcdInk,
                    onClick = {
                        scope.launch {
                            val ok = sendWearMessage(context, "/digivpet/care_action", "FEED")
                            statusNote = if (ok) "Sent Feed to phone" else "Phone disconnected"
                        }
                    }
                )
            }

            item {
                WearActionChip(
                    label = "Train Partner",
                    tag = "wear_train_chip",
                    accentColor = lcdInk,
                    onClick = {
                        scope.launch {
                            val ok = sendWearMessage(context, "/digivpet/care_action", "TRAIN")
                            statusNote = if (ok) "Sent Train to phone" else "Phone disconnected"
                        }
                    }
                )
            }

            item {
                WearActionChip(
                    label = "Clean Habitat",
                    tag = "wear_clean_chip",
                    accentColor = lcdInk,
                    onClick = {
                        scope.launch {
                            val ok = sendWearMessage(context, "/digivpet/care_action", "CLEAN")
                            statusNote = if (ok) "Sent Clean to phone" else "Phone disconnected"
                        }
                    }
                )
            }

            item {
                WearActionChip(
                    label = if (partner.sleeping) "Wake Up" else "Lights Off",
                    tag = "wear_sleep_chip",
                    accentColor = lcdInk,
                    onClick = {
                        scope.launch {
                            val ok = sendWearMessage(context, "/digivpet/care_action", "SLEEP")
                            statusNote = if (ok) "Toggled sleep on phone" else "Phone disconnected"
                        }
                    }
                )
            }

            item {
                WearActionChip(
                    label = "Sync From Phone",
                    tag = "wear_sync_chip",
                    accentColor = lcdAccent,
                    onClick = {
                        scope.launch {
                            val ok = sendWearMessage(context, "/digivpet/request_sync", "SYNC")
                            statusNote = if (ok) "Sync requested" else "Phone disconnected"
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun WearStatText(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp
    )
}

@Composable
private fun WearActionChip(
    label: String,
    tag: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Chip(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .testTag(tag),
        colors = ChipDefaults.secondaryChipColors(
            backgroundColor = Color(0xFF1A2230),
            contentColor = accentColor
        ),
        label = {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}

private suspend fun isWearApiAvailable(api: GoogleApi<*>): Boolean {
    return runCatching {
        withTimeoutOrNull(2_000L) {
            GoogleApiAvailability.getInstance().checkApiAvailability(api).awaitWearResult()
            true
        } ?: false
    }.getOrDefault(false)
}

private suspend fun sendWearMessage(
    context: Context,
    path: String,
    payload: String
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        withTimeoutOrNull(3_500L) {
            val nodeClient = Wearable.getNodeClient(context)
            if (!isWearApiAvailable(nodeClient)) return@withTimeoutOrNull false
            val nodes = nodeClient.connectedNodes.awaitWearResult()
            if (nodes.isEmpty()) return@withTimeoutOrNull false
            val bytes = payload.toByteArray(Charsets.UTF_8)
            val msgClient = Wearable.getMessageClient(context)
            nodes.forEach { node ->
                msgClient.sendMessage(node.id, path, bytes).awaitWearResult()
            }
            true
        } ?: false
    }.getOrDefault(false)
}

private suspend fun <T> Task<T>.awaitWearResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { err ->
        if (cont.isActive) cont.resumeWithException(err)
    }
    addOnCanceledListener {
        if (cont.isActive) cont.cancel()
    }
}
