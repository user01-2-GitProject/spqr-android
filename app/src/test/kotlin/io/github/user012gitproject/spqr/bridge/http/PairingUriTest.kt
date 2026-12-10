package io.github.user012gitproject.spqr.bridge.http

import io.github.user012gitproject.spqr.bridge.pairing.PairingUri
import io.github.user012gitproject.spqr.bridge.pairing.formatShortFingerprint
import org.junit.Assert.*
import org.junit.Test

class PairingUriTest {
  private val fingerprint = "abcdEFgh" + "A".repeat(35)
  private val valid = "spqr://pair?v=1&h=100.101.102.103:8787&n=Jimmy%27s%20desktop&fp=$fingerprint&c=ABCDE-FGHJK"

  @Test fun parsesAndNormalizesPairingPayload() {
    val pair = PairingUri.parse(valid).getOrThrow()
    assertEquals("100.101.102.103", pair.host)
    assertEquals(8787, pair.port)
    assertEquals("Jimmy's desktop", pair.bridgeName)
    assertEquals("ABCD-EFGH", formatShortFingerprint(pair.fingerprint))
    assertEquals("010AB-CDEFG", PairingUri.parse(valid.replace("ABCDE-FGHJK", "oiOab-cdefg")).getOrThrow().code)
    assertFalse(pair.toString().contains(pair.code))
  }

  @Test fun rejectsInvalidAndAmbiguousPayloadsWithoutEchoingInput() {
    val invalid = listOf(
      valid.replace("spqr:", "http:"), valid.replace("//pair?", "//other?"), valid.replace("v=1", "v=2"),
      valid.replace(":8787", ":0"), valid.replace(":8787", ":65536"), valid.replace(":8787", ""),
      valid.replace(fingerprint, "toosmall"), valid.replace("ABCDE-FGHJK", "ABCDE-UUUUU"),
      valid.substringBefore("&c="), valid + "&v=1", valid + "#fragment",
      valid.replace("n=Jimmy%27s%20desktop", "n=%00"), valid.replace("100.", "user%40100."),
    )
    for (raw in invalid) {
      val error = PairingUri.parse(raw).exceptionOrNull()
      assertEquals("Invalid SPQR pairing QR", error?.message)
      assertNull(error?.cause)
    }
  }
}
