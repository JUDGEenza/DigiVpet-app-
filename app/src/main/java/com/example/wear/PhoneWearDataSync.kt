package com.example.wear

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.example.data.local.LocalPartner
import com.example.data.local.LocalStepFitness
import com.example.model.DigimonCatalog
import com.example.model.DigimonSpecies
import com.example.ui.sprite.DigimonSprites
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.GoogleApi
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.Asset
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class WearWatchFaceTheme(
    val id: String,
    val label: String
) {
    OLIVE_LCD("olive_lcd", "90s Olive LCD"),
    CYBER_CYAN("cyber_cyan", "Cyber Cyan"),
    CREST_AMBER("crest_amber", "Crest Amber");

    companion object {
        fun fromId(id: String?): WearWatchFaceTheme =
            entries.firstOrNull { it.id == id } ?: OLIVE_LCD
    }
}

data class ConnectedWatchNode(
    val id: String,
    val displayName: String,
    val isNearby: Boolean
)

object PhoneWearDataSync {
    const val PATH_PARTNER_STATE = "/digivpet/partner_state"
    const val PATH_CARE_ACTION = "/digivpet/care_action"
    const val PATH_REQUEST_SYNC = "/digivpet/request_sync"

    private suspend fun isWearApiAvailable(api: GoogleApi<*>): Boolean {
        return runCatching {
            withTimeoutOrNull(2_000L) {
                GoogleApiAvailability.getInstance().checkApiAvailability(api).awaitResult()
                true
            } ?: false
        }.getOrDefault(false)
    }

    suspend fun fetchConnectedWatches(context: Context): List<ConnectedWatchNode> =
        withContext(Dispatchers.IO) {
            runCatching {
                withTimeoutOrNull(3_500L) {
                    val nodeClient = Wearable.getNodeClient(context)
                    if (!isWearApiAvailable(nodeClient)) return@withTimeoutOrNull emptyList()
                    val nodes = nodeClient.connectedNodes.awaitResult()
                    nodes.map { node ->
                        ConnectedWatchNode(
                            id = node.id,
                            displayName = node.displayName,
                            isNearby = node.isNearby
                        )
                    }
                } ?: emptyList()
            }.getOrDefault(emptyList())
        }

    suspend fun pushPartnerStateToWatch(
        context: Context,
        partner: LocalPartner,
        stepFitness: LocalStepFitness?,
        theme: WearWatchFaceTheme,
        showStepRing: Boolean
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val dataClient = Wearable.getDataClient(context)
            if (!isWearApiAvailable(dataClient)) {
                return@runCatching 0
            }

            val species = DigimonCatalog.getById(partner.speciesId)
            val evolutionReady = DigimonCatalog.readyEvolutions(partner).isNotEmpty()
            val spriteBitmap = renderWatchSpriteBitmap(species, partner.sleeping, theme)
            val spriteAsset = bitmapToAsset(spriteBitmap)

            val putDataMapRequest = PutDataMapRequest.create(PATH_PARTNER_STATE).apply {
                dataMap.putString("speciesId", partner.speciesId)
                dataMap.putString("speciesName", species.name)
                dataMap.putString("nickname", partner.nickname)
                dataMap.putString("stage", partner.stage)
                dataMap.putInt("level", partner.level)
                dataMap.putInt("xp", partner.xp)
                dataMap.putInt("hunger", partner.hunger)
                dataMap.putInt("happiness", partner.happiness)
                dataMap.putInt("energy", partner.energy)
                dataMap.putInt("discipline", partner.discipline)
                dataMap.putInt("fitnessScore", stepFitness?.fitnessScore ?: 0)
                dataMap.putLong("todaySteps", stepFitness?.todaySteps ?: 0L)
                dataMap.putInt("poopCount", partner.poopCount)
                dataMap.putBoolean("sleeping", partner.sleeping)
                dataMap.putBoolean("sick", partner.sick)
                dataMap.putBoolean("evolutionReady", evolutionReady)
                dataMap.putString("themeId", theme.id)
                dataMap.putBoolean("showStepRing", showStepRing)
                dataMap.putLong("updatedAtMillis", System.currentTimeMillis())
                dataMap.putAsset("spriteAsset", spriteAsset)
            }
            val request = putDataMapRequest.asPutDataRequest().setUrgent()
            withTimeoutOrNull(4_000L) {
                dataClient.putDataItem(request).awaitResult()
                val nodes = Wearable.getNodeClient(context).connectedNodes.awaitResult()
                nodes.size
            } ?: 0
        }
    }

    private fun renderWatchSpriteBitmap(
        species: DigimonSpecies,
        sleeping: Boolean,
        theme: WearWatchFaceTheme
    ): Bitmap {
        val sizePx = 128
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.TRANSPARENT)

        val frames = DigimonSprites.getFrames(species.spriteKey)
        val grid = if (sleeping) frames.frameB else frames.frameA
        val px = sizePx / 18f
        val offset = px

        val paint = Paint().apply { isAntiAlias = false }
        for (row in grid.indices) {
            val line = grid[row]
            for (col in line.indices) {
                val ch = line[col]
                if (ch == '.') continue
                paint.color = when (theme) {
                    WearWatchFaceTheme.OLIVE_LCD -> when (ch) {
                        '#' -> 0xFF9BBC6F.toInt()
                        '1' -> 0xFFC5DF9B.toInt()
                        '2' -> 0xFF83A25B.toInt()
                        '3' -> 0xFF6B8A4E.toInt()
                        '4' -> 0xFFE2F5C4.toInt()
                        else -> 0xFF9BBC6F.toInt()
                    }
                    WearWatchFaceTheme.CYBER_CYAN -> when (ch) {
                        '#' -> 0xFF22D3EE.toInt()
                        '1' -> species.primaryHex.toInt()
                        '2' -> species.accentHex.toInt()
                        '3' -> 0xFFF8FAFC.toInt()
                        '4' -> 0xFFFFFFFF.toInt()
                        else -> 0xFF22D3EE.toInt()
                    }
                    WearWatchFaceTheme.CREST_AMBER -> when (ch) {
                        '#' -> 0xFFF59E0B.toInt()
                        '1' -> species.primaryHex.toInt()
                        '2' -> 0xFFFCD34D.toInt()
                        '3' -> 0xFFF8FAFC.toInt()
                        '4' -> 0xFFFFFFFF.toInt()
                        else -> 0xFFF59E0B.toInt()
                    }
                }
                val left = offset + col * px
                val top = offset + row * px
                canvas.drawRect(left, top, left + px + 0.5f, top + px + 0.5f, paint)
            }
        }
        return bitmap
    }

    private fun bitmapToAsset(bitmap: Bitmap): Asset {
        return ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            Asset.createFromBytes(stream.toByteArray())
        }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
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
