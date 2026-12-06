package io.github.user012gitproject.spqr.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import io.github.user012gitproject.spqr.ui.theme.LocalSpqrStyle
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeSwatchScreenshotTest {
  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun regularThemeSwatch_rendersAllVariants() {
    composeTestRule.captureVariants("theme_swatch_regular", roman = false) {
      ThemeSwatch()
    }
  }

  @Test
  fun romanThemeSwatch_rendersAllVariants() {
    composeTestRule.captureVariants("theme_swatch_roman", roman = true) {
      ThemeSwatch()
    }
  }
}

@Composable
private fun ThemeSwatch() {
  val style = LocalSpqrStyle.current
  Surface(color = MaterialTheme.colorScheme.surface) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(text = "SPQR", style = style.wordmark, color = MaterialTheme.colorScheme.onSurface)
      Text(
        text = if (style.roman) "Roman palette" else "Regular palette",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(
          text = "Agent bubble",
          modifier = Modifier.padding(12.dp),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(
          text = "My bubble",
          modifier = Modifier.padding(12.dp),
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SwatchChip("Primary", MaterialTheme.colorScheme.primary)
        SwatchChip("General", style.generalGlow)
        SwatchChip("Legion", style.legionaryGlow)
      }
      Button(onClick = {}) {
        Text("Action")
      }
    }
  }
}

@Composable
private fun SwatchChip(label: String, color: Color) {
  Row(
    modifier =
      Modifier
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
        .padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier =
        Modifier
          .size(16.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(color),
    )
    Text(text = label, style = MaterialTheme.typography.labelMedium)
  }
}
