package com.cooreo.loftlauncher.core.system

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.content.res.Resources
import android.graphics.*
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cooreo.loftlauncher.LoftApplication
import com.cooreo.loftlauncher.core.designsystem.Scene
import com.cooreo.loftlauncher.core.model.Room
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Inverse of SystemUI's center zoom. Preserve the scene's inset relative to the window. */
internal data class MirrorTransform(val scale: Float, val dx: Float, val dy: Float)
internal fun mirrorTransform(w: Int, h: Int, left: Float, top: Float, zoom: Float): MirrorTransform {
    val scale = 1f / zoom.coerceIn(1f, 1.2f)
    return MirrorTransform(scale, w * (1-scale)/2 + left*scale, h * (1-scale)/2 + top*scale)
}

@SuppressLint("DiscouragedApi")
internal fun systemZoom(): Float {
    if (Build.VERSION.SDK_INT < 30) return 1f
    return runCatching {
        val system = Resources.getSystem()
        val res = system.getIdentifier("config_wallpaperMaxScale", "dimen", "android")
        system.getFloat(res).coerceIn(1f,1.2f)
    }.getOrDefault(1f)
}

@Suppress("DEPRECATION")
private fun Context.displayBounds(): Rect {
    val wm = getSystemService(WindowManager::class.java) ?: error("Display unavailable")
    if (Build.VERSION.SDK_INT >= 30) return wm.currentWindowMetrics.bounds
    val metrics = DisplayMetrics()
    wm.defaultDisplay.getRealMetrics(metrics)
    return Rect(0,0,metrics.widthPixels,metrics.heightPixels)
}

private val wallpaperWrites = Mutex()
private data class SnapshotKey(val room: Room, val weather: Weather?, val hour: Int, val width: Int,
    val height: Int, val transform: MirrorTransform)

@Composable
fun WallpaperMirror(app: LoftApplication, scene: Scene, room: Room, overscan: Int, ready: Boolean) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val display = LocalConfiguration.current
    val weather = LocalWeather.current
    val hour = LocalHour.current
    var last by remember { mutableStateOf<SnapshotKey?>(null) }
    LaunchedEffect(scene, room, overscan, ready, display, weather, hour) {
        if (!ready) return@LaunchedEffect
        // Ignore transient pager, edit, keyboard, camera and window-inset changes.
        delay(1100)
        if (!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return@LaunchedEffect
        try {
            val bounds = context.displayBounds()
            val w = bounds.width(); val h = bounds.height()
            val origin = scene.windowOrigin
            val zoom = if (overscan < 0) systemZoom() else 1f + overscan / 100f
            val transform = mirrorTransform(w,h,origin.x,origin.y,zoom)
            // Closing a portal or drawer should not rewrite an unchanged wallpaper.
            val key = SnapshotKey(room,weather,hour,w,h,transform)
            if (last == key) return@LaunchedEffect
            val source = scene.layer.toImageBitmap().asAndroidBitmap()
            withContext(Dispatchers.IO) {
                wallpaperWrites.withLock {
                    val manager = WallpaperManager.getInstance(app)
                    check(manager.isWallpaperSupported && manager.isSetWallpaperAllowed)
                    val bitmap = if (source.config == Bitmap.Config.HARDWARE) source.copy(Bitmap.Config.ARGB_8888,false) else source
                    val output = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
                    val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
                        shader = BitmapShader(bitmap,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP).apply {
                            setLocalMatrix(Matrix().apply {
                                setScale(transform.scale, transform.scale)
                                postTranslate(transform.dx, transform.dy)
                            })
                        }
                    }
                    Canvas(output).drawRect(0f,0f,w.toFloat(),h.toFloat(),paint)
                    ensureActive()
                    manager.setBitmap(output,Rect(0,0,w,h),false,WallpaperManager.FLAG_SYSTEM)
                }
            }
            last = key
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            app.save { it.copy(mirror = false) }
            Toast.makeText(app,"Home wallpaper unavailable. Mirroring paused.",Toast.LENGTH_LONG).show()
        }
    }
}
