package com.cooreo.loftlauncher.core.system

import android.app.PendingIntent
import android.content.*
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Reject missing signers, extra signers, different packages, downgrades and mismatched release metadata. */
internal fun trustedUpgrade(
    appId: String, candidateId: String, current: Long, next: Long,
    installedKeys: Set<String>, candidateKeys: Set<String>, tag: String, apkVersion: String,
) = appId == candidateId && next > current && installedKeys.isNotEmpty() && installedKeys == candidateKeys &&
    ReleaseVersion.parse(tag)?.let { it == ReleaseVersion.parse(apkVersion) } == true

private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
private fun PackageInfo.keyDigests(): Set<String> = signingInfo?.apkContentsSigners.orEmpty().map {
    MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).hex()
}.toSet()

internal object UpdateInstaller {
    private val installation = Mutex()

    @Suppress("DEPRECATION")
    suspend fun install(context: Context, release: ReleaseAsset) = withContext(Dispatchers.IO) {
        installation.withLock {
            val pm = context.packageManager
            check(pm.canRequestPackageInstalls())
            val cache = File(context.cacheDir,"updates").apply { mkdirs() }
            val apk = File.createTempFile("release-", ".apk", cache)
            try {
                val digest = MessageDigest.getInstance("SHA-256")
                readHttps(release.url) { connection ->
                    connection.inputStream.use { source ->
                        apk.outputStream().use { sink ->
                            val buffer = ByteArray(64*1024)
                            var total = 0L
                            while (true) {
                                ensureActive()
                                val read = source.read(buffer)
                                if (read < 0) break
                                total += read
                                check(total <= release.bytes)
                                digest.update(buffer,0,read)
                                sink.write(buffer,0,read)
                            }
                            check(total == release.bytes)
                            sink.fd.sync()
                        }
                    }
                }
                release.digest?.let { check(it.equals("sha256:${digest.digest().hex()}", true)) }
                val installed = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val candidate = requireNotNull(pm.getPackageArchiveInfo(apk.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES))
                check(trustedUpgrade(context.packageName, candidate.packageName, installed.longVersionCode,
                    candidate.longVersionCode, installed.keyDigests(), candidate.keyDigests(), release.tag,
                    candidate.versionName.orEmpty()))
                ensureActive()
                commit(context,apk)
            } finally { apk.delete() }
        }
    }

    private fun commit(context: Context, verified: File) {
        val uri = FileProvider.getUriForFile(context,"${context.packageName}.updates",verified)
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(verified.length())
            if (Build.VERSION.SDK_INT >= 31) setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
        }
        val id = installer.createSession(params)
        try {
            installer.openSession(id).use { session ->
                context.contentResolver.openInputStream(uri)!!.use { source ->
                    session.openWrite("base.apk",0,verified.length()).use { sink -> source.copyTo(sink); session.fsync(sink) }
                }
                // PackageInstaller appends status extras, so the callback must be mutable but explicit and private.
                val mutable = if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
                val result = PendingIntent.getBroadcast(context,id,Intent(context,InstallResultReceiver::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or mutable)
                session.commit(result.intentSender)
            }
        } catch (e: Exception) {
            runCatching { installer.abandonSession(id) }
            throw e
        }
    }
}

class InstallResultReceiver : BroadcastReceiver() {
    @Suppress("DEPRECATION")
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                runCatching { context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    .onFailure { Toast.makeText(context, "Open Loft to retry installation", Toast.LENGTH_SHORT).show() }
            }
            PackageInstaller.STATUS_SUCCESS -> Toast.makeText(context,"Loft updated",Toast.LENGTH_SHORT).show()
            else -> Toast.makeText(context,"Update not installed",Toast.LENGTH_SHORT).show()
        }
    }
}
