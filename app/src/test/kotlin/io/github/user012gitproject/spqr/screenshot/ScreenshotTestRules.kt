package io.github.user012gitproject.spqr.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.user012gitproject.spqr.ui.theme.SpqrTheme

enum class ShotVariant(val suffix: String) {
  Light("light"),
  Dark("dark"),
  LargeFont("large_font"),
}

fun ComposeContentTestRule.captureVariants(
  name: String,
  roman: Boolean = false,
  content: @Composable () -> Unit,
) {
  var activeVariant by mutableStateOf(ShotVariant.Light)
  setContent {
    val baseDensity = LocalDensity.current
    val density =
      if (activeVariant == ShotVariant.LargeFont) {
        Density(baseDensity.density, fontScale = 2f)
      } else {
        baseDensity
      }
    CompositionLocalProvider(LocalDensity provides density) {
      SpqrTheme(roman = roman, darkTheme = activeVariant == ShotVariant.Dark) {
        content()
      }
    }
  }
  ShotVariant.entries.forEach { variant ->
    activeVariant = variant
    waitForIdle()
    onRoot().captureRoboImage("src/test/screenshots/${name}_${variant.suffix}.png")
  }
}
