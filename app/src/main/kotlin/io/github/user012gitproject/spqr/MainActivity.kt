package io.github.user012gitproject.spqr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.user012gitproject.spqr.data.AppSettings
import io.github.user012gitproject.spqr.ui.theme.SpqrTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Screens must apply Modifier.imePadding() / WindowInsets.ime themselves (edge-to-edge).
    enableEdgeToEdge()
    val container = (application as SpqrApp).container
    setContent {
      val settings by container.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
      SpqrTheme(roman = settings.romanMode) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
          MainNavigation(container, settings)
        }
      }
    }
  }
}
