package com.cooreo.loftlauncher.core.data

import com.cooreo.loftlauncher.core.model.*
import java.net.URI
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*

/** An allow-list on navigation matters because backups can come from other people. */
fun safeWebAddress(value: String): String? = runCatching {
    URI(value.trim()).takeIf {
        it.scheme?.lowercase() in setOf("https", "http") && !it.host.isNullOrBlank() && it.userInfo == null && value.length <= 2048
    }?.toASCIIString()
}.getOrNull()

internal object ConfigCodec {
    const val LIMIT = 2 * 1024 * 1024
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        coerceInputValues = true // missing and obsolete enums with defaults
    }
    private val supported = FurnitureKind.entries.map { it.name }.toSet()

    fun decode(bytes: ByteArray): LoftConfig {
        require(bytes.size <= LIMIT)
        val root = json.parseToJsonElement(bytes.decodeToString(throwOnInvalidSequence = true)).jsonObject
        val rooms = requireNotNull(root["rooms"]).jsonArray
        // A future plug-in must not be mistaken for a known, launchable object.
        val compatible = rooms.map { room ->
            val obj = room.jsonObject
            val items = obj["items"]?.jsonArray.orEmpty().filter {
                requireNotNull(it.jsonObject["kind"]).jsonPrimitive.content in supported
            }
            JsonObject(obj + ("items" to JsonArray(items)))
        }
        return normalize(json.decodeFromJsonElement(JsonObject(root + ("rooms" to JsonArray(compatible)))))
    }

    fun encode(config: LoftConfig): ByteArray = json.encodeToString(config).encodeToByteArray().also {
        require(it.size <= LIMIT) { "Backup exceeds 2 MiB" }
    }

    fun normalize(config: LoftConfig): LoftConfig {
        require(config.formatVersion == 1) { "Unsupported backup version" }
        require(config.rooms.size in 1..LoftConfig.MAX_ROOMS)
        require(config.rooms.distinctBy(Room::id).size == config.rooms.size)
        config.place?.let { require(it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0) }
        val rooms = config.rooms.map { room ->
            require(room.id.isNotBlank() && room.id.length <= 128 && room.name.isNotBlank())
            require(room.items.size <= LoftConfig.MAX_ITEMS && room.items.distinctBy(Furniture::id).size == room.items.size)
            room.copy(
                name = room.name.trim().take(32),
                posters = room.posters.filter { it.startsWith("content://") }.take(3),
                items = room.items.map { item ->
                    require(item.id.isNotBlank() && item.id.length <= 128)
                    item.copy(
                        frame = item.frame.bounded(),
                        apps = item.apps?.distinct(),
                        url = safeWebAddress(item.url).orEmpty(),
                        photo = item.photo?.takeIf { it.startsWith("content://") },
                    )
                },
            )
        }
        return config.copy(rooms = rooms, mirrorOverscan = config.mirrorOverscan.coerceIn(-1, 20), drawer = with(config.drawer) {
            copy(scale = scale.coerceIn(75, 140), recent = recent.distinct().take(40), pinned = pinned.distinct())
        })
    }
}
