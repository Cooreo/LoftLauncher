package com.cooreo.loftlauncher.core.model

import com.cooreo.loftlauncher.core.model.FurnitureKind.*

/** Component IDs, not package IDs: one package may export several distinct launchers. */
data class AppEntry(
    val id: String,
    val packageName: String,
    val label: String,
    val installedAt: Long,
    val kind: AppKind,
)

enum class AppKind {
    CHAT, VIDEO, READING, WEATHER, PHOTO, CLOCK, BROWSER, HEALTH, GAME, AUDIO, FOOD,
    SHOPPING, WORK, SOCIAL, TRAVEL, TOOLS, OTHER
}

fun FurnitureKind.autoKinds(): Set<AppKind> = when (this) {
    NIGHT_TABLE -> setOf(AppKind.CHAT)
    WINDOW -> setOf(AppKind.WEATHER)
    PAINTING -> setOf(AppKind.PHOTO)
    CLOCK -> setOf(AppKind.CLOCK)
    STICKY_NOTE -> setOf(AppKind.BROWSER)
    BED -> setOf(AppKind.HEALTH)
    TV, STREAMING_DESK -> setOf(AppKind.VIDEO)
    SHELF -> setOf(AppKind.READING)
    CONSOLE, ARCADE_CABINET, TROPHY_SHELF -> setOf(AppKind.GAME)
    SOFA -> setOf(AppKind.SOCIAL)
    VINYL_PLAYER, MINI_DIVA -> setOf(AppKind.AUDIO)
    COFFEE_TABLE -> setOf(AppKind.TRAVEL)
    FIREPLACE -> setOf(AppKind.TOOLS)
    FRIDGE -> setOf(AppKind.SHOPPING)
    COFFEE_MAKER, GAMING_PC -> setOf(AppKind.WORK)
    STOVE, KITCHEN_COUNTER -> setOf(AppKind.FOOD)
    TRASH_CAN -> emptySet()
}

/** Compile the catch-all once per layout change rather than once per app per frame. */
class Assignments(rooms: List<Room>) {
    private val items = rooms.flatMap(Room::items).filterNot { it.kind == TRASH_CAN }
    private val manual = items.flatMap { it.apps.orEmpty() }.toSet()
    private val automatic = items.filter { it.apps == null }.flatMap { it.kind.autoKinds() }.toSet()

    fun unsorted(app: AppEntry) = app.id !in manual && app.kind !in automatic

    fun contains(item: Furniture, app: AppEntry): Boolean = when (item.kind) {
        TRASH_CAN -> unsorted(app)
        else -> item.apps?.contains(app.id) ?: (app.kind in item.kind.autoKinds())
    }
}
