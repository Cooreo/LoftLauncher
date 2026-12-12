package com.cooreo.loftlauncher.feature.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import com.cooreo.loftlauncher.LoftApplication
import kotlinx.coroutines.*

internal class BackupActions(val export: () -> Unit, val restore: () -> Unit)

@Composable
internal fun rememberBackupActions(app: LoftApplication): BackupActions {
    val scope = rememberCoroutineScope()
    val resolver = app.contentResolver
    fun run(success: String, action: suspend () -> Unit) {
        scope.launch {
            val message = try {
                withContext(Dispatchers.IO) { action() }
                success
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                "Could not read or write a valid Loft backup."
            }
            Toast.makeText(app,message,Toast.LENGTH_LONG).show()
        }
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) run("Layout exported") {
            requireNotNull(resolver.openOutputStream(uri,"wt")).use { app.config.exportTo(it) }
        }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) run("Layout restored") {
            requireNotNull(resolver.openInputStream(uri)).use { app.config.restore(it) }
        }
    }
    return BackupActions({ export.launch("loft_config.json") },{ restore.launch(arrayOf("application/json","text/plain","application/octet-stream")) })
}
