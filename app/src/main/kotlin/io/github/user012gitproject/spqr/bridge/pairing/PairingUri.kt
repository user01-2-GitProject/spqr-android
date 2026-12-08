package io.github.user012gitproject.spqr.bridge.pairing

import java.net.URI
import java.net.URLDecoder
import java.util.Locale

data class PairingUri(val host: String, val port: Int, val bridgeName: String, val fingerprint: String, val code: String) {
  // No credentials in diagnostics, even if a caller logs a parsed URI.
  override fun toString() = "PairingUri(host=$host, port=$port)"

  companion object {
    fun parse(raw: String): Result<PairingUri> = runCatching {
      require(raw.length <= 4096)
      val uri = URI(raw)
      require(uri.scheme == "spqr" && uri.rawAuthority == "pair" && uri.rawPath.isNullOrEmpty() && uri.rawFragment == null)
      val params = mutableMapOf<String, String>()
      for (field in requireNotNull(uri.rawQuery).split("&")) {
        val parts = field.split("=", limit = 2)
        require(parts.size == 2)
        require(params.put(decode(parts[0]), decode(parts[1])) == null)
      }
      require(params["v"] == "1")
      val authority = URI("spqr://" + requireNotNull(params["h"]))
      val host = requireNotNull(authority.host)
      require(authority.port in 1..65535 && authority.rawUserInfo == null && authority.rawPath.isNullOrEmpty() &&
        authority.rawQuery == null && authority.rawFragment == null)
      val name = requireNotNull(params["n"])
      require(name.isNotBlank() && name.none(Char::isISOControl))
      val fp = requireNotNull(params["fp"])
      require(fp.matches(Regex("[A-Za-z0-9_-]{43}")))
      val code = requireNotNull(params["c"]).uppercase(Locale.ROOT).replace('O', '0').replace('I', '1').replace('L', '1')
      require(code.matches(Regex("[0-9A-HJKMNP-TV-Z]{5}-[0-9A-HJKMNP-TV-Z]{5}")))
      PairingUri(host, authority.port, name, fp, code)
    }.recoverCatching {
      // URI's exception message can include the raw input. Drop the cause as well.
      throw IllegalArgumentException("Invalid SPQR pairing QR")
    }

    private fun decode(input: String): String = URLDecoder.decode(input.replace("+", "%2B"), "UTF-8")
  }
}

fun formatShortFingerprint(fp: String) = fp.take(8).uppercase(Locale.ROOT).chunked(4).joinToString("-")
