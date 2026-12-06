package io.github.user012gitproject.spqr.ui

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object ReducedMotion {
  fun isEnabled(context: Context): Boolean =
    Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.ANIMATOR_DURATION_SCALE,
      1f,
    ) == 0f
}

@Composable
fun rememberReducedMotion(): Boolean {
  val context = LocalContext.current
  return remember(context) { ReducedMotion.isEnabled(context) }
}
