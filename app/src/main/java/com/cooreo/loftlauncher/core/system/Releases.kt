package com.cooreo.loftlauncher.core.system

import java.net.URI
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*

internal data class ReleaseVersion(val major: Int, val minor: Int, val patch: Int, val alpha: Int?) : Comparable<ReleaseVersion> {
    override fun compareTo(other: ReleaseVersion) = compareValuesBy(this, other,
        { it.major }, { it.minor }, { it.patch }, { it.alpha == null }, { it.alpha ?: 0 })

    companion object {
        private val format = Regex("""[vV]?(\d+)\.(\d+)\.(\d+)(-alpha(?:[.-]?(\d+))?)?""", RegexOption.IGNORE_CASE)
        fun parse(tag: String): ReleaseVersion? {
            val m = format.matchEntire(tag)?.groupValues ?: return null
            val alpha = if (m[4].isEmpty()) null else if (m[5].isEmpty()) 0 else m[5].toIntOrNull() ?: return null
            return ReleaseVersion(m[1].toIntOrNull() ?: return null, m[2].toIntOrNull() ?: return null,
                m[3].toIntOrNull() ?: return null, alpha)
        }
    }
}

internal data class ReleaseAsset(val tag: String, val url: String, val bytes: Long, val digest: String?)

internal object Releases {
    private const val REPO = "Cooreo/LoftLauncher"
    private const val ENDPOINT = "https://api.github.com/repos/$REPO/releases?per_page=50"

    suspend fun check(installed: String, alpha: Boolean) = withContext(Dispatchers.IO) {
        readHttps(ENDPOINT) { conn ->
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            select(body, installed, alpha)
        }
    }

    fun select(body: String, installed: String, alpha: Boolean): ReleaseAsset? {
        val current = requireNotNull(ReleaseVersion.parse(installed))
        return Json.parseToJsonElement(body).jsonArray.mapNotNull { element ->
            val release = element as? JsonObject ?: return@mapNotNull null
            if (release["draft"]?.jsonPrimitive?.booleanOrNull == true) return@mapNotNull null
            val tag = release["tag_name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val version = ReleaseVersion.parse(tag) ?: return@mapNotNull null
            if (version <= current || (version.alpha != null && !alpha)) return@mapNotNull null
            if (release["prerelease"]?.jsonPrimitive?.booleanOrNull == true && version.alpha == null) return@mapNotNull null
            val assets = release["assets"] as? JsonArray ?: return@mapNotNull null
            val chosen = assets.mapNotNull { asset(it.jsonObject, tag) }
                .maxByOrNull { it.url.contains("universal", ignoreCase = true) } ?: return@mapNotNull null
            version to chosen
        }.maxByOrNull { it.first }?.second
    }

    private fun asset(raw: JsonObject, tag: String): ReleaseAsset? {
        val url = raw["browser_download_url"]?.jsonPrimitive?.contentOrNull ?: return null
        val bytes = raw["size"]?.jsonPrimitive?.longOrNull ?: return null
        val digest = raw["digest"]?.jsonPrimitive?.contentOrNull
        val filename = url.removePrefix("https://github.com/$REPO/releases/download/$tag/")
        if (filename == url || !filename.matches(Regex("""[\w.+%-]+\.apk""")) || filename.contains("debug", true)) return null
        if (digest != null && !digest.matches(Regex("sha256:[a-fA-F0-9]{64}"))) return null
        if (bytes !in 1L..(192L*1024*1024)) return null
        return ReleaseAsset(tag,url,bytes,digest)
    }
}

private val downloadHosts = setOf("api.github.com", "github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")

internal fun <T> readHttps(endpoint: String, read: (HttpsURLConnection) -> T): T {
    var url = URL(endpoint)
    repeat(5) {
        val uri = URI(url.toString())
        require(uri.scheme == "https" && uri.host in downloadHosts && uri.port in listOf(-1,443) && uri.userInfo == null)
        val connection = url.openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("User-Agent", "LoftLauncher-Android")
            when (connection.responseCode) {
                200 -> return read(connection)
                301, 302, 303, 307, 308 -> url = URL(url, requireNotNull(connection.getHeaderField("Location")))
                else -> error("Request failed (${connection.responseCode})")
            }
        } finally { connection.disconnect() }
    }
    error("Too many redirects")
}
