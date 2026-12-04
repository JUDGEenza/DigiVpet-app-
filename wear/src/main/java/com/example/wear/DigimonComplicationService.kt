package com.example.wear

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.MonochromaticImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DigimonComplicationService : SuspendingComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val sample = WearPartnerSnapshot(
            nickname = "Agumon",
            level = 4,
            energy = 88,
            fitnessScore = 76,
            todaySteps = 6420L
        )
        return buildComplicationData(type, sample, tapIntent = null, spriteIcon = null)
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val (snapshot, spriteBitmap) = withContext(Dispatchers.IO) {
            WearPartnerStore.load(applicationContext) to WearPartnerStore.loadSpriteBitmap(applicationContext)
        }
        val launchIntent = Intent(applicationContext, WearDigiviceActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapIntent = runCatching {
            PendingIntent.getActivity(
                applicationContext,
                request.complicationInstanceId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }.getOrNull()

        val spriteIcon = spriteBitmap?.let { bmp ->
            runCatching { Icon.createWithBitmap(bmp) }.getOrNull()
        }

        return buildComplicationData(
            type = request.complicationType,
            snapshot = snapshot,
            tapIntent = tapIntent,
            spriteIcon = spriteIcon
        )
    }

    private fun buildComplicationData(
        type: ComplicationType,
        snapshot: WearPartnerSnapshot,
        tapIntent: PendingIntent?,
        spriteIcon: Icon?
    ): ComplicationData? {
        val fallbackIcon = Icon.createWithResource(applicationContext, R.drawable.ic_digimon_complication)
        val monoIcon = MonochromaticImage.Builder(fallbackIcon).build()
        val smallImage = SmallImage.Builder(spriteIcon ?: fallbackIcon, SmallImageType.ICON).build()

        val displayName = snapshot.nickname.ifBlank { snapshot.speciesName.ifBlank { "Digimon" } }
        val statusBadge = when {
            snapshot.evolutionReady -> "EVO!"
            snapshot.sleeping -> "ZZZ"
            snapshot.sick -> "SICK"
            else -> "LV.${snapshot.level}"
        }

        val descText = PlainComplicationText.Builder(
            "$displayName Level ${snapshot.level}, Fitness ${snapshot.fitnessScore}%, Energy ${snapshot.energy}%"
        ).build()

        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(statusBadge).build(),
                    contentDescription = descText
                )
                    .setTitle(PlainComplicationText.Builder(displayName.take(7)).build())
                    .setMonochromaticImage(monoIcon)
                    .setTapAction(tapIntent)
                    .build()
            }

            ComplicationType.LONG_TEXT -> {
                val stepsLabel = if (snapshot.todaySteps > 0) "${snapshot.todaySteps} stp" else "NRG ${snapshot.energy}%"
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(
                        "$displayName • $statusBadge • FIT ${snapshot.fitnessScore}%"
                    ).build(),
                    contentDescription = descText
                )
                    .setTitle(PlainComplicationText.Builder(stepsLabel).build())
                    .setSmallImage(smallImage)
                    .setTapAction(tapIntent)
                    .build()
            }

            ComplicationType.RANGED_VALUE -> {
                RangedValueComplicationData.Builder(
                    value = snapshot.fitnessScore.toFloat().coerceIn(0f, 100f),
                    min = 0f,
                    max = 100f,
                    contentDescription = descText
                )
                    .setText(PlainComplicationText.Builder("${snapshot.fitnessScore}%").build())
                    .setTitle(PlainComplicationText.Builder("FIT").build())
                    .setMonochromaticImage(monoIcon)
                    .setTapAction(tapIntent)
                    .build()
            }

            ComplicationType.SMALL_IMAGE -> {
                SmallImageComplicationData.Builder(
                    smallImage = smallImage,
                    contentDescription = descText
                )
                    .setTapAction(tapIntent)
                    .build()
            }

            ComplicationType.MONOCHROMATIC_IMAGE -> {
                MonochromaticImageComplicationData.Builder(
                    monochromaticImage = monoIcon,
                    contentDescription = descText
                )
                    .setTapAction(tapIntent)
                    .build()
            }

            else -> null
        }
    }
}
