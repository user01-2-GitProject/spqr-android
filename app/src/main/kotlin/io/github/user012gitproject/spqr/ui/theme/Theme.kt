package io.github.user012gitproject.spqr.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class SpqrStyle(
  val roman: Boolean,
  val generalGlow: Color,
  val legionaryGlow: Color,
  val wordmark: TextStyle,
  val watermark: TextStyle,
)

val LocalSpqrStyle =
  staticCompositionLocalOf {
    SpqrStyle(
      roman = false,
      generalGlow = RegularLightColorScheme.primary,
      legionaryGlow = RegularLightColorScheme.tertiary,
      wordmark =
        TextStyle(
          fontFamily = FontFamily.Default,
          fontWeight = FontWeight.SemiBold,
          fontSize = 24.sp,
        ),
      watermark =
        TextStyle(
          fontFamily = FontFamily.Default,
          fontWeight = FontWeight.Medium,
          fontSize = 72.sp,
          letterSpacing = 6.sp,
        ),
    )
  }

@Composable
fun SpqrTheme(
  roman: Boolean = false,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      roman && darkTheme -> RomanDarkColorScheme
      roman -> RomanLightColorScheme
      darkTheme -> RegularDarkColorScheme
      else -> RegularLightColorScheme
    }

  val spqrStyle =
    if (roman) {
      SpqrStyle(
        roman = true,
        generalGlow = RomanGoldGlow,
        legionaryGlow = RomanRedGlow,
        wordmark =
          TextStyle(
            fontFamily = Cinzel,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            letterSpacing = 2.sp,
          ),
        watermark =
          TextStyle(
            fontFamily = Cinzel,
            fontWeight = FontWeight.SemiBold,
            fontSize = 72.sp,
            letterSpacing = 6.sp,
          ),
      )
    } else {
      SpqrStyle(
        roman = false,
        generalGlow = colorScheme.primary,
        legionaryGlow = colorScheme.tertiary,
        wordmark =
          TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
          ),
        watermark =
          TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 72.sp,
            letterSpacing = 6.sp,
          ),
      )
    }

  CompositionLocalProvider(LocalSpqrStyle provides spqrStyle) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
