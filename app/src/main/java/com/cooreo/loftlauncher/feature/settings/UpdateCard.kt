package com.cooreo.loftlauncher.feature.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cooreo.loftlauncher.BuildConfig
import com.cooreo.loftlauncher.LoftApplication
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.system.*
import kotlinx.coroutines.*

/** Owned by the settings screen, not a recycled lazy-list item. No background checks or silent installs. */
internal class UpdateState(private val app: LoftApplication, private val scope: CoroutineScope) {
    var release by mutableStateOf<ReleaseAsset?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var status by mutableStateOf("Check GitHub Releases when you want to update.")
        private set

    fun check(alpha: Boolean) {
        if (busy) return
        busy = true
        status = "Checking Cooreo/LoftLauncher…"
        scope.launch {
            try {
                release = Releases.check(BuildConfig.VERSION_NAME, alpha)
                status = release?.let { "${it.tag} available · ${it.bytes/1_048_576} MB" } ?: "No newer compatible release found."
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                status = "Could not check for updates. Try again later."
            } finally { busy = false }
        }
    }

    fun install(asset: ReleaseAsset) {
        if (busy) return
        if (!app.packageManager.canRequestPackageInstalls()) {
            status = "Allow this source in Android, then return and tap Install again."
            runCatching { app.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${app.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                .onFailure { status = "Install permission is unavailable on this device." }
            return
        }
        busy = true
        status = "Downloading and checking the signing key…"
        scope.launch {
            try {
                UpdateInstaller.install(app,asset)
                status = "Confirm the update in Android."
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                status = "Update stopped. Check the download, version and signing key."
            } finally { busy = false }
        }
    }
}

@Composable
internal fun UpdateCard(controller: UpdateState, alpha: Boolean, changeChannel: (Boolean) -> Unit) {
    Text("Loft Launcher ${BuildConfig.VERSION_NAME}", color = Ice)
    Caption(controller.status)
    if (controller.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("Check now", true) { controller.check(alpha) }
            controller.release?.let { asset -> Pill("Install ${asset.tag}") { controller.install(asset) } }
        }
        Toggle("Include alpha releases", alpha, changeChannel)
    }
    Text("Only newer APKs signed by this installation’s key are accepted.", color = Color.White.a(.72f),
        style = MaterialTheme.typography.bodySmall)
}
