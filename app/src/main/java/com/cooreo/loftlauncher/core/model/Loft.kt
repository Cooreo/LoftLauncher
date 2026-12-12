package com.cooreo.loftlauncher.core.model

import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
enum class Architecture(val title: String) {
    COZY("Cozy Minimalist"), TEEN("Teen Room"), KIDS("Kids Room"), VOXEL("Blocky / Voxel"),
    GIRLY("Girly Room"), GEOMETRY("Geometry Dash")
}

@Serializable
enum class NeonTheme(val title: String) {
    SONIC("Sonic Wave"), ASTRAL("Astral Divinity"), CORRIDOR("Death Corridor")
}

@Serializable
enum class Palette(val title: String) {
    LINEN("Warm Linen"), SAGE("Botanical Sage"), MIDNIGHT("Midnight Cozy"), FOREST("Forest Night"),
    EMBER("Warm Ember"), OLED("OLED Pitch Black"), ROSE("Blush Rose"), BLUE("Baby Blue"),
    LAVENDER("Lavender Night"), SAPPHIRE("Deep Sapphire")
}

@Serializable
enum class ChargingEffect(val title: String) {
    MATCH("Match Room Style"), ORB("Liquid Orb"), AURORA("Aurora Ribbons"), PLASMA("Cyber Plasma"),
    ORBIT("Cosmic Orbit"), VOXEL("Redstone Voxel")
}

@Serializable
enum class FurnitureKind(val title: String) {
    NIGHT_TABLE("Night table"), TV("Television"), SHELF("Book shelf"), TRASH_CAN("Trash can"),
    WINDOW("Window"), PAINTING("Painting"), CLOCK("Clock"), STICKY_NOTE("Sticky note"), BED("Bed"),
    CONSOLE("Game console"), SOFA("Sofa"), FIREPLACE("Fireplace"), VINYL_PLAYER("Vinyl player"),
    COFFEE_TABLE("Coffee table"), FRIDGE("Fridge"), COFFEE_MAKER("Coffee maker"), STOVE("Stove"),
    KITCHEN_COUNTER("Kitchen counter"), GAMING_PC("Gaming PC"), ARCADE_CABINET("Arcade cabinet"),
    STREAMING_DESK("Streaming desk"), TROPHY_SHELF("Trophy shelf"), MINI_DIVA("Mini Diva")
}

/** Interior coordinates, excluding the safe areas occupied by the top and bottom controls. */
@Serializable
data class Frame(val x: Float, val y: Float, val width: Float, val height: Float) {
    fun bounded(): Frame {
        require(listOf(x, y, width, height).all { it.isFinite() })
        val w = width.coerceIn(MIN, WIDTH)
        val h = height.coerceIn(MIN, HEIGHT)
        return Frame(x.coerceIn(0f, WIDTH - w), y.coerceIn(0f, HEIGHT - h), w, h)
    }

    companion object {
        const val WIDTH = 412f
        const val HEIGHT = 600f
        const val MIN = 44f
    }
}

@Serializable
data class Furniture(
    val id: String,
    val kind: FurnitureKind,
    val frame: Frame,
    /** null follows the app category, empty explicitly clears this object. */
    val apps: List<String>? = null,
    val url: String = "",
    val photo: String? = null,
    val crt: Boolean = true,
)

@Serializable
data class Room(
    val id: String,
    val name: String,
    val items: List<Furniture> = emptyList(),
    val style: Architecture = Architecture.COZY,
    val palette: Palette = Palette.LINEN,
    val neon: NeonTheme = NeonTheme.SONIC,
    val posters: List<String> = emptyList(),
) {
    fun change(id: String, edit: (Furniture) -> Furniture) =
        copy(items = items.map { if (it.id == id) edit(it) else it })

    companion object {
        fun create(name: String) = Room(UUID.randomUUID().toString(), name.trim())
    }
}

@Serializable
enum class AppFilter(val title: String) { ALL("All"), PINNED("Pinned"), RECENT("Recent"), GAMES("Games"), UNSORTED("Unsorted") }

@Serializable
enum class AppSort(val title: String) { AZ("A–Z"), NEWEST("Newest"), RECENT("Recent") }

@Serializable
data class DrawerOptions(
    val scale: Int = 100,
    val grid: Boolean = true,
    val sort: AppSort = AppSort.AZ,
    val pinned: List<String> = emptyList(),
    val recent: List<String> = emptyList(),
) {
    fun record(id: String) = copy(recent = (listOf(id) + (recent - id)).take(40))
    fun pin(id: String) = copy(pinned = if (id in pinned) pinned - id else pinned + id)
}

@Serializable
data class Schedule(
    val enabled: Boolean = false,
    val morning: Palette = Palette.LINEN,
    val afternoon: Palette = Palette.EMBER,
    val night: Palette = Palette.MIDNIGHT,
)

@Serializable
data class Place(val latitude: Double, val longitude: Double)

@Serializable
data class LoftConfig(
    val formatVersion: Int = 1,
    val rooms: List<Room>,
    val drawer: DrawerOptions = DrawerOptions(),
    val schedule: Schedule = Schedule(),
    val charging: ChargingEffect = ChargingEffect.MATCH,
    val chargingEnabled: Boolean = true,
    val place: Place? = null,
    val calls: Boolean = false,
    val mirror: Boolean = false,
    val mirrorOverscan: Int = -1,
    val alpha: Boolean = false,
    val onboarded: Boolean = false,
) {
    fun changeRoom(roomId: String, edit: (Room) -> Room) =
        copy(rooms = rooms.map { if (it.id == roomId) edit(it) else it })

    companion object {
        const val MAX_ROOMS = 16
        const val MAX_ITEMS = 32
        fun initial() = LoftConfig(rooms = defaultRooms())
    }
}
