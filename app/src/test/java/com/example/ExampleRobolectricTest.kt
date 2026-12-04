package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.health.StepFitnessManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("DigiVPet", appName)
  }

  @Test
  fun `step fitness score scales cleanly with daily goal`() {
    assertEquals(0, StepFitnessManager.computeFitnessScore(0L, 8000L))
    assertEquals(50, StepFitnessManager.computeFitnessScore(4000L, 8000L))
    assertEquals(100, StepFitnessManager.computeFitnessScore(8000L, 8000L))
    assertEquals(100, StepFitnessManager.computeFitnessScore(12500L, 8000L))
    assertTrue(StepFitnessManager.todayDateKey().matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
  }
}
