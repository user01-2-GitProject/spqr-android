package io.github.user012gitproject.spqr.ui.chat

private val numerals = listOf(
  1000 to "M", 900 to "CM", 500 to "D", 400 to "CD", 100 to "C", 90 to "XC",
  50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I",
)

internal fun Int.toRoman(): String {
  if (this !in 1..3999) return toString()
  var remaining = this
  return buildString {
    for ((value, numeral) in numerals) {
      repeat(remaining / value) { append(numeral) }
      remaining %= value
    }
  }
}
