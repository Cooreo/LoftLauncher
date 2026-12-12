package com.cooreo.loftlauncher.core.system

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.cooreo.loftlauncher.core.designsystem.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

enum class PhoneState { IDLE, RINGING, ACTIVE }

private fun Context.allowed() = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED

private fun phoneState(code: Int) = when (code) {
    TelephonyManager.CALL_STATE_RINGING -> PhoneState.RINGING
    TelephonyManager.CALL_STATE_OFFHOOK -> PhoneState.ACTIVE
    else -> PhoneState.IDLE
}

@RequiresApi(31)
private class CallObserver(val onState: (PhoneState) -> Unit) : TelephonyCallback(), TelephonyCallback.CallStateListener {
    override fun onCallStateChanged(state: Int) = onState(phoneState(state))
}

/** Only an enum leaves the observer. No audio, caller identifiers, contacts or call history. */
@SuppressLint("MissingPermission")
@Suppress("DEPRECATION")
internal fun phoneStates(context: Context) = callbackFlow {
    val service = context.getSystemService(TelephonyManager::class.java)
    if (service == null || !context.allowed()) { trySend(PhoneState.IDLE); close(); return@callbackFlow }
    if (Build.VERSION.SDK_INT >= 31) {
        val listener = CallObserver { trySend(it) }
        service.registerTelephonyCallback(context.mainExecutor, listener)
        awaitClose { runCatching { service.unregisterTelephonyCallback(listener) } }
    } else {
        val listener = object : PhoneStateListener() {
            override fun onCallStateChanged(code: Int, unused: String?) { trySend(phoneState(code)) }
        }
        service.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
        awaitClose { runCatching { service.listen(listener, PhoneStateListener.LISTEN_NONE) } }
    }
}

@Composable
fun CallOptIn(enabled: Boolean, change: (Boolean) -> Unit) {
    val context = LocalContext.current
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { change(it) }
    val on = enabled && context.allowed()
    Caption("The bedside phone can react to ringing and active calls. Loft only reads call state while on screen.")
    Pill(if (on) "Turn off call state" else "Enable call state", selected = on) {
        if (on) change(false) else request.launch(Manifest.permission.READ_PHONE_STATE)
    }
}
