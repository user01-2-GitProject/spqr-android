package io.github.user012gitproject.spqr.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import io.github.user012gitproject.spqr.ui.main.MainScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MainScreenScreenshotTest {
  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun mainScreen_rendersAllVariants() {
    composeTestRule.captureVariants("main_screen") {
      MainScreen(data = listOf("Android"))
    }
  }
}
