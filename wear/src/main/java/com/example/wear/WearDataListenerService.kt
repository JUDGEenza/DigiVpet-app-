package com.example.wear

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.Asset
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataItem
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import java.util.concurrent.TimeUnit

class WearDataListenerService : WearableListenerService() {

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        var updated = false
        runCatching {
            for (event in dataEvents) {
                if (event.type == DataEvent.TYPE_CHANGED &&
                    event.dataItem.uri.path == PATH_PARTNER_STATE
                ) {
                    processPartnerDataItem(applicationContext, event.dataItem)
                    updated = true
                }
            }
        }
        if (updated) {
            runCatching {
                ComplicationDataSourceUpdateRequester.create(
                    applicationContext,
                    ComponentName(applicationContext, DigimonComplicationService::class.java)
                ).requestUpdateAll()
            }
        }
    }

    internal fun processPartnerDataItem(context: Context, dataItem: DataItem) {
        val map = DataMapItem.fromDataItem(dataItem).dataMap
        val asset: Asset? = map.getAsset("spriteAsset")
        val bitmap = asset?.let { decodeAssetBitmap(context, it) }

        val snapshot = WearPartnerSnapshot(
            speciesId = map.getString("speciesId", "agumon"),
            speciesName = map.getString("speciesName", "Agumon"),
            nickname = map.getString("nickname", "Agumon"),
            stage = map.getString("stage", "ROOKIE"),
            level = map.getInt("level", 1),
            xp = map.getInt("xp", 0),
            hunger = map.getInt("hunger", 80),
            happiness = map.getInt("happiness", 80),
            energy = map.getInt("energy", 85),
            discipline = map.getInt("discipline", 55),
            fitnessScore = map.getInt("fitnessScore", 0),
            todaySteps = map.getLong("todaySteps", 0L),
            poopCount = map.getInt("poopCount", 0),
            sleeping = map.getBoolean("sleeping", false),
            sick = map.getBoolean("sick", false),
            evolutionReady = map.getBoolean("evolutionReady", false),
            themeId = map.getString("themeId", "olive_lcd"),
            showStepRing = map.getBoolean("showStepRing", true),
            updatedAtMillis = map.getLong("updatedAtMillis", System.currentTimeMillis())
        )
        WearPartnerStore.save(context, snapshot, bitmap)
    }

    private fun decodeAssetBitmap(context: Context, asset: Asset): Bitmap? {
        return runCatching {
            val response = Tasks.await(
                Wearable.getDataClient(context).getFdForAsset(asset),
                5,
                TimeUnit.SECONDS
            )
            try {
                response.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } finally {
                runCatching { response.release() }
            }
        }.getOrNull()
    }

    companion object {
        const val PATH_PARTNER_STATE = "/digivpet/partner_state"
    }
}
