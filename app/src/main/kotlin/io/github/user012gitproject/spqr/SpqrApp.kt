package io.github.user012gitproject.spqr

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SpqrApp : Application() {
  val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this, appScope)
  }
}
