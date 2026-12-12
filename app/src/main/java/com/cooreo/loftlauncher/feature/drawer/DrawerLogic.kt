package com.cooreo.loftlauncher.feature.drawer

import com.cooreo.loftlauncher.core.model.*
import java.text.Normalizer

/** Catalog order is already locale-collated. Stable sorts use that order as the tie breaker. */
internal fun filteredApps(
    catalog: List<AppEntry>, rooms: List<Room>, options: DrawerOptions, filter: AppFilter, query: String,
): List<AppEntry> {
    val search = query.trim()
    val ranks = options.recent.withIndex().associate { it.value to it.index }
    val pins = options.pinned.toSet()
    val assignments = if (filter == AppFilter.UNSORTED) Assignments(rooms) else null
    val matches = catalog.filter { app ->
        (app.label.contains(search, true) || app.packageName.contains(search, true)) && when (filter) {
            AppFilter.ALL -> true
            AppFilter.PINNED -> app.id in pins
            AppFilter.GAMES -> app.kind == AppKind.GAME
            AppFilter.RECENT -> app.id in ranks
            AppFilter.UNSORTED -> assignments!!.unsorted(app)
        }
    }
    return when (options.sort) {
        AppSort.AZ -> matches
        AppSort.NEWEST -> matches.sortedByDescending(AppEntry::installedAt)
        AppSort.RECENT -> matches.sortedBy { ranks[it.id] ?: Int.MAX_VALUE }
    }
}

internal const val LETTERS = "#ABCDEFGHIJKLMNOPQRSTUVWXYZ"

internal fun initial(label: String): Char = Normalizer.normalize(label.trim(), Normalizer.Form.NFD)
    .firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' } ?: '#'

internal fun letterTargets(apps: List<AppEntry>): List<Int> {
    val starts = mutableMapOf<Char, Int>()
    apps.forEachIndexed { index, entry -> starts.putIfAbsent(initial(entry.label), index) }
    return LETTERS.mapIndexed { i, _ ->
        LETTERS.drop(i).firstNotNullOfOrNull { starts[it] } ?: (apps.size - 1).coerceAtLeast(0)
    }
}

internal fun shouldDismiss(fraction: Float, velocityDp: Float) =
    velocityDp > 900f || (fraction > .24f && velocityDp > -650f)

/** Return only the part of a nested delta which belongs to the sheet, in physical pixels. */
internal fun takeDelta(offset: Float, distance: Float, delta: Float, atStart: Boolean): Float {
    if (offset <= 0f && (!atStart || delta < 0f)) return 0f
    return (offset + delta).coerceIn(0f, distance) - offset
}
