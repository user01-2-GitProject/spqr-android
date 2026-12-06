package io.github.user012gitproject.spqr.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
  @Test
  fun allColorSchemes_meetWcagAaTextContrast() {
    val schemes =
      listOf(
        "RegularLight" to RegularLightColorScheme,
        "RegularDark" to RegularDarkColorScheme,
        "RomanLight" to RomanLightColorScheme,
        "RomanDark" to RomanDarkColorScheme,
      )

    for ((name, scheme) in schemes) {
      assertMinContrast("$name onSurface/surface", scheme.onSurface, scheme.surface)
      assertMinContrast("$name onSurfaceVariant/surface", scheme.onSurfaceVariant, scheme.surface)
      assertMinContrast("$name onSurface/surfaceContainer", scheme.onSurface, scheme.surfaceContainer)
      assertMinContrast(
        "$name onPrimaryContainer/primaryContainer",
        scheme.onPrimaryContainer,
        scheme.primaryContainer,
      )
      assertMinContrast("$name onPrimary/primary", scheme.onPrimary, scheme.primary)
    }
  }

  private fun assertMinContrast(label: String, fg: Color, bg: Color) {
    val ratio = contrastRatio(fg, bg)
    assertTrue("$label contrast $ratio < 4.5", ratio >= 4.5)
  }

  private fun contrastRatio(fg: Color, bg: Color): Double {
    val l1 = relativeLuminance(fg)
    val l2 = relativeLuminance(bg)
    val hi = max(l1, l2)
    val lo = min(l1, l2)
    return (hi + 0.05) / (lo + 0.05)
  }

  private fun relativeLuminance(color: Color): Double {
    fun linearize(channel: Float): Double {
      val c = channel.toDouble()
      return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * linearize(color.red) +
      0.7152 * linearize(color.green) +
      0.0722 * linearize(color.blue)
  }
}
