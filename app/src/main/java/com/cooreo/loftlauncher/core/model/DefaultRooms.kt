package com.cooreo.loftlauncher.core.model

import com.cooreo.loftlauncher.core.model.FurnitureKind.*

/** Back-to-front display order also defines hit testing for overlapping objects. */
internal fun defaultRooms(): List<Room> {
    fun item(kind: FurnitureKind, x: Int, y: Int, width: Int, height: Int) =
        Furniture(kind.name, kind, Frame(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat()))
    return listOf(
        Room("bedroom", "Bedroom", listOf(
            item(WINDOW, 30, 18, 142, 206),
            item(PAINTING, 196, 32, 96, 113),
            item(CLOCK, 316, 48, 65, 65),
            item(SHELF, 225, 152, 162, 77),
            item(STICKY_NOTE, 68, 239, 61, 63),
            item(TV, 190, 242, 180, 114),
            item(CONSOLE, 201, 349, 161, 70),
            item(NIGHT_TABLE, 14, 311, 103, 165),
            item(BED, 110, 389, 275, 178),
            item(TRASH_CAN, 29, 490, 59, 80),
        )),
        Room("lounge", "Living Room", listOf(
            item(WINDOW, 27, 28, 184, 231),
            item(PAINTING, 248, 58, 115, 134),
            item(SHELF, 29, 266, 153, 68),
            item(FIREPLACE, 206, 227, 184, 218),
            item(VINYL_PLAYER, 25, 332, 114, 97),
            item(SOFA, 13, 389, 260, 137),
            item(COFFEE_TABLE, 187, 487, 197, 99),
        ), palette = Palette.EMBER),
        Room("kitchen", "Kitchen", listOf(
            item(WINDOW, 155, 20, 158, 196),
            item(CLOCK, 40, 42, 73, 73),
            item(STICKY_NOTE, 332, 78, 57, 57),
            item(FRIDGE, 13, 171, 127, 327),
            item(KITCHEN_COUNTER, 140, 327, 145, 165),
            item(COFFEE_MAKER, 158, 225, 93, 110),
            item(STOVE, 279, 270, 121, 228),
            item(TRASH_CAN, 320, 504, 58, 79),
        ), palette = Palette.SAGE),
        Room("gaming", "Gaming Room", listOf(
            item(TROPHY_SHELF, 28, 53, 224, 99),
            item(MINI_DIVA, 175, 33, 74, 105),
            item(CLOCK, 307, 49, 70, 70),
            item(STREAMING_DESK, 16, 192, 242, 296),
            item(ARCADE_CABINET, 266, 177, 132, 329),
            item(GAMING_PC, 41, 382, 99, 147),
            item(CONSOLE, 158, 492, 171, 80),
        ), palette = Palette.SAPPHIRE),
    )
}
