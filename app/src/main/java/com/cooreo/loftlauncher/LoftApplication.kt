package com.cooreo.loftlauncher

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.widget.Toast
import com.cooreo.loftlauncher.core.data.AppRepository
import com.cooreo.loftlauncher.core.data.ConfigStore
import com.cooreo.loftlauncher.core.model.AppEntry
import com.cooreo.loftlauncher.core.model.LoftConfig
import kotlinx.coroutines.*

class LoftApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val config by lazy { ConfigStore(filesDir) }
    lateinit var apps: AppRepository
        private set

    override fun onCreate() {
        super.onCreate()
        scope.launch { config.load() }
        apps = AppRepository(this, scope)
    }

    fun save(change: (LoftConfig) -> LoftConfig) {
        scope.launch {
            try {
                config.update(change)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                Toast.makeText(this@LoftApplication, "Could not save changes", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun open(app: AppEntry) {
        if (apps.catalog.value.byId[app.id] == null) return
        val component = ComponentName.unflattenFromString(app.id) ?: return
        runCatching { startActivity(Intent.makeMainActivity(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)) }
            .onSuccess { save { it.copy(drawer = it.drawer.record(app.id)) } }
            .onFailure { Toast.makeText(this, "App is unavailable", Toast.LENGTH_SHORT).show() }
    }
}
