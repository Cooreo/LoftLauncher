package com.cooreo.loftlauncher.core.data

import android.content.*
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.cooreo.loftlauncher.core.model.AppEntry
import com.cooreo.loftlauncher.core.model.AppKind
import java.text.Collator
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppCatalog(
    val entries: List<AppEntry> = emptyList(),
    val icons: Map<String, ImageBitmap> = emptyMap(),
    val loaded: Boolean = false,
) {
    val byId = entries.associateBy(AppEntry::id)
}

class PackageChangeReceiver(private val changed: (String, Boolean) -> Unit) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pkg = intent.data?.schemeSpecificPart ?: return
        // A replacement emits REMOVED, ADDED and REPLACED; re-rasterize only once.
        if (intent.action != Intent.ACTION_PACKAGE_REPLACED && intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return
        changed(pkg, intent.action == Intent.ACTION_PACKAGE_REMOVED)
    }
}

/** Process lifetime: one initial query then a serialized delta stream, including events during boot. */
class AppRepository(private val context: Context, scope: CoroutineScope) {
    private val pm = context.packageManager
    private val size = (52 * context.resources.displayMetrics.density).roundToInt().coerceIn(96, 180)
    private val mutable = MutableStateFlow(AppCatalog())
    val catalog = mutable.asStateFlow()
    private val changes = Channel<Pair<String, Boolean>>(Channel.UNLIMITED)

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, PackageChangeReceiver { pkg, removed ->
            changes.trySend(pkg to removed)
        }, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        scope.launch(Dispatchers.IO) {
            refresh(null, false)
            for ((pkg, removed) in changes) refresh(pkg, removed)
        }
    }

    @Suppress("DEPRECATION")
    private fun refresh(pkg: String?, removed: Boolean) {
        val old = mutable.value
        val apps = old.entries.filterNot { it.packageName == pkg }.associateByTo(mutableMapOf(), AppEntry::id)
        val icons = old.icons.filterKeys { it in apps }.toMutableMap()
        if (!removed && pkg != context.packageName) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg)
            val results = runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
            val installs = mutableMapOf<String, Long>()
            for (info in results) {
                val activity = info.activityInfo ?: continue
                val name = activity.packageName
                if (!activity.exported || name == context.packageName) continue
                val id = ComponentName(name, activity.name).flattenToString()
                if (id in apps) continue
                val label = runCatching { info.loadLabel(pm).toString().trim() }.getOrNull().orEmpty().ifBlank { name }
                val installed = installs.getOrPut(name) { runCatching { pm.getPackageInfo(name, 0).firstInstallTime }.getOrDefault(0) }
                apps[id] = AppEntry(id, name, label, installed, classify(activity.applicationInfo.category, name, label))
                // An uninstalled or broken drawable must not abort the initial scan.
                runCatching { rounded(info) }.getOrNull()?.let { icons[id] = it }
            }
        }
        val collator = Collator.getInstance()
        mutable.value = AppCatalog(apps.values.sortedWith { a, b -> collator.compare(a.label, b.label) }, icons, true)
    }

    private fun rounded(info: ResolveInfo): ImageBitmap {
        val drawable = info.loadIcon(pm).mutate()
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val radius = size * .24f
        canvas.clipPath(Path().apply {
            addRoundRect(0f, 0f, size.toFloat(), size.toFloat(), radius, radius, Path.Direction.CW)
        })
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        output.prepareToDraw()
        return output.asImageBitmap()
    }
}

internal fun classify(category: Int, packageName: String, label: String): AppKind {
    val key = "$packageName $label".lowercase()
    fun matches(vararg words: String) = words.any { it in key }
    return when {
        category == ApplicationInfo.CATEGORY_GAME -> AppKind.GAME
        matches("dialer", "phone", "messag", "telegram", "whatsapp", "signal", "discord", "chat", "viber", "voip", "sms", "skype", "mail") -> AppKind.CHAT
        matches("browser", "chrome", "firefox", "brave", "opera", "duckduckgo", "microsoft.emmx") -> AppKind.BROWSER
        matches("health", "sleep", "fitness", "meditat", "yoga", "fitbit", "strava") -> AppKind.HEALTH
        matches("clock", "alarm") -> AppKind.CLOCK
        matches("weather", "forecast") -> AppKind.WEATHER
        matches("shopping", "grocery", "amazon.mshop", "store", "ebay") -> AppKind.SHOPPING
        matches("food", "kitchen", "recipe", "ubereats", "delivery", "cook") -> AppKind.FOOD
        category == ApplicationInfo.CATEGORY_VIDEO || matches("youtube", "netflix", "twitch", "video") -> AppKind.VIDEO
        category == ApplicationInfo.CATEGORY_AUDIO || matches("music", "spotify", "podcast") -> AppKind.AUDIO
        category == ApplicationInfo.CATEGORY_IMAGE || matches("camera", "gallery", "photo") -> AppKind.PHOTO
        category == ApplicationInfo.CATEGORY_NEWS || matches("book", "reader", "kindle", "news") -> AppKind.READING
        category == ApplicationInfo.CATEGORY_MAPS || matches("maps", "travel", "transit") -> AppKind.TRAVEL
        category == ApplicationInfo.CATEGORY_PRODUCTIVITY || matches("notes", "docs", "calendar") -> AppKind.WORK
        category == ApplicationInfo.CATEGORY_SOCIAL -> AppKind.SOCIAL
        matches("settings", "calculator", "files", "compass") -> AppKind.TOOLS
        else -> AppKind.OTHER
    }
}
