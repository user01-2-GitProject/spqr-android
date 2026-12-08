package io.github.user012gitproject.spqr.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsStoreTest {
  @get:Rule val tempFolder = TemporaryFolder()

  private fun createStore(file: File, scope: CoroutineScope): SettingsStore =
    SettingsStore(
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { file },
      ),
    )

  @Test
  fun defaults_matchInitialValues() = runTest {
    val file = File(tempFolder.root, "defaults.preferences_pb")
    val store = createStore(file, backgroundScope)
    val initial = store.settings.first()
    assertFalse(initial.romanMode)
    assertFalse(initial.welcomeCompleted)
    assertEquals("", initial.profileName)
    assertEquals("initial", initial.profileIconKey)
    assertNull(initial.visibleAgentIds)
    assertFalse(initial.pendingRomanIntro)
  }

  @Test
  fun setRomanModeFromSettings_setsAndConsumesPendingIntro() = runTest {
    val file = File(tempFolder.root, "roman.preferences_pb")
    val store = createStore(file, backgroundScope)

    store.setRomanMode(on = true, fromSettings = false)
    assertTrue(store.settings.first().romanMode)
    assertFalse(store.settings.first().pendingRomanIntro)

    store.setRomanMode(on = true, fromSettings = true)
    assertTrue(store.settings.first().pendingRomanIntro)

    store.consumeRomanIntro()
    val afterConsume = store.settings.first()
    assertTrue(afterConsume.romanMode)
    assertFalse(afterConsume.pendingRomanIntro)
  }

  @Test
  fun clearProfile_resetsNameAndIcon() = runTest {
    val file = File(tempFolder.root, "profile.preferences_pb")
    val store = createStore(file, backgroundScope)

    store.setProfile(name = "Jimmy", iconKey = "shield")
    val saved = store.settings.first()
    assertEquals("Jimmy", saved.profileName)
    assertEquals("shield", saved.profileIconKey)

    store.clearProfile()
    val cleared = store.settings.first()
    assertEquals("", cleared.profileName)
    assertEquals("initial", cleared.profileIconKey)
  }

  @Test
  fun settings_persistAcrossStoreRecreation() = runTest {
    val file = File(tempFolder.root, "persist.preferences_pb")
    val writerJob = SupervisorJob()
    val writerScope = CoroutineScope(writerJob + Dispatchers.IO)
    try {
      val writer = createStore(file, writerScope)
      writer.markWelcomeCompleted()
      writer.setRomanMode(on = true, fromSettings = true)
      writer.setVisibleAgents(setOf("claude", "codex"))
    } finally {
      // Wait for DataStore to release the file before creating another store.
      writerJob.cancelAndJoin()
    }

    val reader = createStore(file, backgroundScope)
    val loaded = reader.settings.first()
    assertTrue(loaded.welcomeCompleted)
    assertTrue(loaded.romanMode)
    assertTrue(loaded.pendingRomanIntro)
    assertEquals(setOf("claude", "codex"), loaded.visibleAgentIds)
  }
}
