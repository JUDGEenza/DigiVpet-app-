package com.example.wear

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import android.net.Uri
import com.google.android.gms.wearable.DataItem
import com.google.android.gms.wearable.DataItemAsset
import com.google.android.gms.wearable.PutDataMapRequest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WearAppRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<WearDigiviceActivity>()

    @Before
    fun resetStore() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WearPartnerStore.clear(context)
        WearPartnerStore.load(context)
    }

    @Test
    fun wearDigiviceActivity_rendersPartnerAndExercisesAllChipsWithoutCrashing() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wear_partner_card").assertIsDisplayed()
        composeRule.onNodeWithText("Agumon • LV.1").assertIsDisplayed()

        listOf(
            "wear_feed_chip",
            "wear_train_chip",
            "wear_clean_chip",
            "wear_sleep_chip",
            "wear_sync_chip"
        ).forEach { tag ->
            composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun wearPartnerStore_persistsClampedSnapshotAndAtomicSpriteBitmap() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val saved = WearPartnerSnapshot(
            speciesId = "greymon",
            speciesName = "Greymon",
            nickname = "Rex",
            stage = "CHAMPION",
            level = 7,
            hunger = 120,
            fitnessScore = 92,
            todaySteps = 7400L,
            evolutionReady = true,
            themeId = "cyber_cyan"
        )
        WearPartnerStore.save(context, saved, bmp)

        val loaded = WearPartnerStore.load(context)
        assertEquals("Rex", loaded.nickname)
        assertEquals(7, loaded.level)
        assertEquals(100, loaded.hunger)
        assertEquals(92, loaded.fitnessScore)
        assertEquals("cyber_cyan", loaded.themeId)
        assertNotNull(WearPartnerStore.loadSpriteBitmap(context))
    }

    @Test
    fun wearPartnerStore_fallsBackSafelyWhenNicknameBlank() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WearPartnerStore.save(
            context,
            WearPartnerSnapshot(speciesName = "Gabumon", nickname = "   ", themeId = "crest_amber"),
            spriteBitmap = null
        )
        val loaded = WearPartnerStore.load(context)
        assertEquals("Gabumon", loaded.nickname)
        assertEquals("crest_amber", loaded.themeId)
    }

    @Test
    fun digimonComplicationService_servesAllSupportedTypesWithAndWithoutBitmap() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = Robolectric.setupService(DigimonComplicationService::class.java)
        val supported = listOf(
            ComplicationType.SHORT_TEXT,
            ComplicationType.LONG_TEXT,
            ComplicationType.RANGED_VALUE,
            ComplicationType.SMALL_IMAGE,
            ComplicationType.MONOCHROMATIC_IMAGE
        )

        // With default vector icon
        supported.forEach { type ->
            assertNotNull("Preview null for $type", service.getPreviewData(type))
            val live = service.onComplicationRequest(
                ComplicationRequest(
                    complicationInstanceId = 1,
                    complicationType = type,
                    immediateResponseRequired = true
                )
            )
            assertNotNull("Live complication null for $type", live)
        }

        // With synced partner bitmap
        val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        WearPartnerStore.save(
            context,
            WearPartnerSnapshot(nickname = "WarGreymon", level = 12, fitnessScore = 100, evolutionReady = true),
            bmp
        )
        supported.forEach { type ->
            val live = service.onComplicationRequest(
                ComplicationRequest(
                    complicationInstanceId = 2,
                    complicationType = type,
                    immediateResponseRequired = true
                )
            )
            assertNotNull("Live complication with bitmap null for $type", live)
        }
        assertTrue(WearPartnerStore.load(context).evolutionReady)
    }

    @Test
    fun wearDataListenerService_parsesDataMapRequestWithoutCrashing() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = Robolectric.setupService(WearDataListenerService::class.java)
        val request = PutDataMapRequest.create(WearDataListenerService.PATH_PARTNER_STATE).apply {
            dataMap.putString("speciesId", "garurumon")
            dataMap.putString("speciesName", "Garurumon")
            dataMap.putString("nickname", "Fang")
            dataMap.putInt("level", 6)
            dataMap.putInt("fitnessScore", 84)
            dataMap.putLong("todaySteps", 6720L)
            dataMap.putString("themeId", "cyber_cyan")
        }
        val putReq = request.asPutDataRequest()
        val dataItem = object : DataItem {
            override fun getUri(): Uri = putReq.uri
            override fun getData(): ByteArray? = putReq.data
            override fun setData(data: ByteArray?): DataItem = this
            override fun getAssets(): Map<String, DataItemAsset> = emptyMap()
            override fun freeze(): DataItem = this
            override fun isDataValid(): Boolean = true
        }
        service.processPartnerDataItem(context, dataItem)

        val loaded = WearPartnerStore.load(context)
        assertEquals("Fang", loaded.nickname)
        assertEquals(6, loaded.level)
        assertEquals(84, loaded.fitnessScore)
        assertEquals(6720L, loaded.todaySteps)
        assertEquals("cyber_cyan", loaded.themeId)
    }
}
