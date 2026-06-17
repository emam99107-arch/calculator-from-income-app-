package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
    assertEquals("Calculator 2026", appName)
  }

  @Test
  fun `test calculator expression parser`() {
    val parser = CalculatorParser()
    // Standard operations
    assertEquals(5.0, parser.parse("2 + 3", false), 0.001)
    assertEquals(10.0, parser.parse("2 * 5", false), 0.001)
    assertEquals(3.5, parser.parse("7 / 2", false), 0.001)
    assertEquals(5.0, parser.parse("10 - 5", false), 0.001)
    
    // Parentheses and scientific functions
    assertEquals(1.0, parser.parse("sin(90)", true), 0.001)
    assertEquals(0.5, parser.parse("sin(30)", true), 0.001)
    assertEquals(8.0, parser.parse("2 ^ 3", false), 0.001)
  }
}
