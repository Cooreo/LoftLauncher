package com.cooreo.loftlauncher.core.system

import android.content.Intent
import android.graphics.ImageDecoder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.*
import kotlin.math.roundToInt

@Composable
fun rememberPhotoPicker(select: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            select(uri.toString())
        }.onFailure { Toast.makeText(context, "Choose an image with lasting access", Toast.LENGTH_SHORT).show() }
    }
    return { picker.launch(arrayOf("image/*")) }
}

/** ImageDecoder applies EXIF orientation, including reflections. Decode at most 1024 px per side. */
@Composable
fun rememberPhoto(source: String?): ImageBitmap? {
    val resolver = LocalContext.current.contentResolver
    val bitmap by produceState<ImageBitmap?>(null, source) {
        value = null
        if (source == null) return@produceState
        value = withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(source)
                require(resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission })
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                    val w = info.size.width
                    val h = info.size.height
                    val ratio = 1024f / maxOf(w, h)
                    if (ratio < 1f) decoder.setTargetSize((w * ratio).roundToInt().coerceAtLeast(1), (h * ratio).roundToInt().coerceAtLeast(1))
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }.asImageBitmap()
            }.getOrNull()
        }
    }
    return bitmap
}
