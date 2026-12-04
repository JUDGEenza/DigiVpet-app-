package com.example

import com.example.health.StepFitnessManager
import com.example.model.DigimonCatalog
import com.example.model.DigimonShowLoreCatalog
import com.example.wear.WearWatchFaceTheme
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun stepFitnessScore_scalesAndClamps() {
    assertEquals(0, StepFitnessManager.computeFitnessScore(0L, 8000L))
    assertEquals(50, StepFitnessManager.computeFitnessScore(4000L, 8000L))
    assertEquals(100, StepFitnessManager.computeFitnessScore(8000L, 8000L))
    assertEquals(100, StepFitnessManager.computeFitnessScore(15000L, 8000L))
    assertTrue(StepFitnessManager.todayDateKey().matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
  }

  @Test
  fun showLore_coversAllCatalogSpecies() {
    assertEquals(35, DigimonCatalog.allSpecies.size)
    DigimonCatalog.allSpecies.forEach { species ->
      val lore = DigimonShowLoreCatalog.getFor(species.id)
      assertTrue("Missing anime series for ${species.id}", lore.animeSeries.isNotBlank())
      assertTrue("Missing show summary for ${species.id}", lore.showSummary.isNotBlank())
      assertNotEquals("Digimon Animated Series", lore.animeSeries)
    }
  }

  @Test
  fun wearWatchFaceTheme_fromIdResolvesExpectedThemes() {
    assertEquals(WearWatchFaceTheme.OLIVE_LCD, WearWatchFaceTheme.fromId("olive_lcd"))
    assertEquals(WearWatchFaceTheme.CYBER_CYAN, WearWatchFaceTheme.fromId("cyber_cyan"))
    assertEquals(WearWatchFaceTheme.CREST_AMBER, WearWatchFaceTheme.fromId("crest_amber"))
    assertEquals(WearWatchFaceTheme.OLIVE_LCD, WearWatchFaceTheme.fromId("unknown"))
    assertEquals(WearWatchFaceTheme.OLIVE_LCD, WearWatchFaceTheme.fromId(null))
  }
}
