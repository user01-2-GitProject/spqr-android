package io.github.user012gitproject.spqr.ui.chat

import org.junit.Assert.assertEquals
import org.junit.Test

class RomanNumeralTest {
  @Test
  fun formatsSupportedTaskNumbersAndFallsBackOutsideRange() {
    mapOf(
      0 to "0", 1 to "I", 4 to "IV", 9 to "IX", 14 to "XIV", 40 to "XL",
      90 to "XC", 400 to "CD", 1994 to "MCMXCIV", 3999 to "MMMCMXCIX", 4000 to "4000",
    ).forEach { (number, expected) -> assertEquals(expected, number.toRoman()) }
  }
}
