package io.github.user012gitproject.spqr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.user012gitproject.spqr.ui.theme.LocalSpqrStyle
import io.github.user012gitproject.spqr.ui.theme.SpqrTheme

class ThemePreviewActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val systemDark = isSystemInDarkTheme()
      var roman by rememberSaveable { mutableStateOf(false) }
      var dark by rememberSaveable { mutableStateOf(systemDark) }
      SpqrTheme(roman = roman, darkTheme = dark) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
          Column(
            modifier =
              Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(stringResource(R.string.theme_preview_wordmark), style = LocalSpqrStyle.current.wordmark)
            Text(stringResource(R.string.theme_preview_note), style = MaterialTheme.typography.bodyMedium)

            FilterChip(selected = !roman, onClick = { roman = false }, label = {
              Text(stringResource(R.string.theme_preview_regular))
            }, modifier = Modifier.fillMaxWidth())
            FilterChip(selected = roman, onClick = { roman = true }, label = {
              Text(stringResource(R.string.theme_preview_roman))
            }, modifier = Modifier.fillMaxWidth())
            FilterChip(selected = !dark, onClick = { dark = false }, label = {
              Text(stringResource(R.string.theme_preview_light))
            }, modifier = Modifier.fillMaxWidth())
            FilterChip(selected = dark, onClick = { dark = true }, label = {
              Text(stringResource(R.string.theme_preview_dark))
            }, modifier = Modifier.fillMaxWidth())

            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surfaceContainer,
              contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
              Text(stringResource(R.string.theme_preview_agent_sample), modifier = Modifier.padding(12.dp))
            }
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
              Text(stringResource(R.string.theme_preview_owner_sample), modifier = Modifier.padding(12.dp))
            }
            Button(onClick = { finish() }) { Text(stringResource(R.string.theme_preview_close)) }
          }
        }
      }
    }
  }
}
