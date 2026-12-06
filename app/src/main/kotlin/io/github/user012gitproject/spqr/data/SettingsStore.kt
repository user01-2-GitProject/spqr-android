package io.github.user012gitproject.spqr.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AppSettings(
  val romanMode: Boolean = false,
  val welcomeCompleted: Boolean = false,
  val profileName: String = "",
  val profileIconKey: String = "initial",
  val visibleAgentIds: Set<String>? = null,
  val pendingRomanIntro: Boolean = false,
)

class SettingsStore internal constructor(
  private val dataStore: DataStore<Preferences>,
) {
  constructor(context: Context) : this(context.settingsDataStore)

  val settings: Flow<AppSettings> =
    dataStore.data
      .catch { exception ->
        if (exception is IOException) emit(emptyPreferences()) else throw exception
      }.map { prefs ->
        AppSettings(
          romanMode = prefs[KEY_ROMAN_MODE] ?: false,
          welcomeCompleted = prefs[KEY_WELCOME_COMPLETED] ?: false,
          profileName = prefs[KEY_PROFILE_NAME] ?: "",
          profileIconKey = prefs[KEY_PROFILE_ICON_KEY] ?: "initial",
          visibleAgentIds =
            if (prefs.contains(KEY_VISIBLE_AGENT_IDS)) prefs[KEY_VISIBLE_AGENT_IDS] else null,
          pendingRomanIntro = prefs[KEY_PENDING_ROMAN_INTRO] ?: false,
        )
      }

  suspend fun setRomanMode(on: Boolean, fromSettings: Boolean) {
    dataStore.edit { prefs ->
      prefs[KEY_ROMAN_MODE] = on
      if (fromSettings && on) {
        prefs[KEY_PENDING_ROMAN_INTRO] = true
      } else if (!on) {
        prefs[KEY_PENDING_ROMAN_INTRO] = false
      }
    }
  }

  suspend fun markWelcomeCompleted() {
    dataStore.edit { prefs ->
      prefs[KEY_WELCOME_COMPLETED] = true
    }
  }

  suspend fun consumeRomanIntro() {
    dataStore.edit { prefs ->
      prefs[KEY_PENDING_ROMAN_INTRO] = false
    }
  }

  suspend fun setProfile(name: String, iconKey: String) {
    dataStore.edit { prefs ->
      prefs[KEY_PROFILE_NAME] = name
      prefs[KEY_PROFILE_ICON_KEY] = iconKey
    }
  }

  suspend fun clearProfile() {
    dataStore.edit { prefs ->
      prefs[KEY_PROFILE_NAME] = ""
      prefs[KEY_PROFILE_ICON_KEY] = "initial"
    }
  }

  suspend fun setVisibleAgents(ids: Set<String>?) {
    dataStore.edit { prefs ->
      if (ids == null) {
        prefs.remove(KEY_VISIBLE_AGENT_IDS)
      } else {
        prefs[KEY_VISIBLE_AGENT_IDS] = ids
      }
    }
  }

  private companion object {
    val KEY_ROMAN_MODE = booleanPreferencesKey("roman_mode")
    val KEY_WELCOME_COMPLETED = booleanPreferencesKey("welcome_completed")
    val KEY_PROFILE_NAME = stringPreferencesKey("profile_name")
    val KEY_PROFILE_ICON_KEY = stringPreferencesKey("profile_icon_key")
    val KEY_VISIBLE_AGENT_IDS = stringSetPreferencesKey("visible_agent_ids")
    val KEY_PENDING_ROMAN_INTRO = booleanPreferencesKey("pending_roman_intro")
  }
}
