package com.cooreo.loftlauncher.feature.furniture.common

import com.cooreo.loftlauncher.core.model.FurnitureKind
import com.cooreo.loftlauncher.feature.furniture.nighttable.*
import com.cooreo.loftlauncher.feature.furniture.tv.*
import com.cooreo.loftlauncher.feature.furniture.shelf.*
import com.cooreo.loftlauncher.feature.furniture.trashcan.*
import com.cooreo.loftlauncher.feature.furniture.window.*
import com.cooreo.loftlauncher.feature.furniture.painting.*
import com.cooreo.loftlauncher.feature.furniture.clock.*
import com.cooreo.loftlauncher.feature.furniture.stickynote.*
import com.cooreo.loftlauncher.feature.furniture.bed.*
import com.cooreo.loftlauncher.feature.furniture.console.*
import com.cooreo.loftlauncher.feature.furniture.livingroom.sofa.*
import com.cooreo.loftlauncher.feature.furniture.livingroom.fireplace.*
import com.cooreo.loftlauncher.feature.furniture.livingroom.vinylplayer.*
import com.cooreo.loftlauncher.feature.furniture.livingroom.coffeetable.*
import com.cooreo.loftlauncher.feature.furniture.kitchen.fridge.*
import com.cooreo.loftlauncher.feature.furniture.kitchen.coffeemaker.*
import com.cooreo.loftlauncher.feature.furniture.kitchen.stove.*
import com.cooreo.loftlauncher.feature.furniture.kitchen.kitchencounter.*
import com.cooreo.loftlauncher.feature.furniture.gaming.gamingpc.*
import com.cooreo.loftlauncher.feature.furniture.gaming.arcadecabinet.*
import com.cooreo.loftlauncher.feature.furniture.gaming.streamingdesk.*
import com.cooreo.loftlauncher.feature.furniture.gaming.trophyshelf.*
import com.cooreo.loftlauncher.feature.furniture.gaming.minidiva.*

private val modules = listOf(
    FurnitureModule(FurnitureKind.NIGHT_TABLE, 480, { NightTableRenderer(it) }, ::NightTableOpenAnimation, { NightTablePanel() }),
    FurnitureModule(FurnitureKind.TV, 740, { TvRenderer(it) }, ::TvOpenAnimation, { TvPanel() }),
    FurnitureModule(FurnitureKind.SHELF, 810, { ShelfRenderer(it) }, ::ShelfOpenAnimation, { ShelfPanel() }),
    FurnitureModule(FurnitureKind.TRASH_CAN, 470, { TrashCanRenderer(it) }, ::TrashCanOpenAnimation, { TrashCanPanel() }),
    FurnitureModule(FurnitureKind.WINDOW, 560, { WindowRenderer(it) }, ::WindowOpenAnimation, { WindowPanel() }),
    FurnitureModule(FurnitureKind.PAINTING, 460, { PaintingRenderer(it) }, ::PaintingOpenAnimation, { PaintingPanel() }),
    FurnitureModule(FurnitureKind.CLOCK, 330, { ClockRenderer(it) }, ::ClockOpenAnimation, { ClockPanel() }),
    FurnitureModule(FurnitureKind.STICKY_NOTE, 430, { StickyNoteRenderer(it) }, ::StickyNoteOpenAnimation, { StickyNotePanel() }),
    FurnitureModule(FurnitureKind.BED, 510, { BedRenderer(it) }, ::BedOpenAnimation, { BedPanel() }),
    FurnitureModule(FurnitureKind.CONSOLE, 490, { ConsoleRenderer(it) }, ::ConsoleOpenAnimation, { ConsolePanel() }),
    FurnitureModule(FurnitureKind.SOFA, 480, { SofaRenderer(it) }, ::SofaOpenAnimation, { SofaPanel() }),
    FurnitureModule(FurnitureKind.FIREPLACE, 520, { FireplaceRenderer(it) }, ::FireplaceOpenAnimation, { FireplacePanel() }),
    FurnitureModule(FurnitureKind.VINYL_PLAYER, 610, { VinylPlayerRenderer(it) }, ::VinylPlayerOpenAnimation, { VinylPlayerPanel() }),
    FurnitureModule(FurnitureKind.COFFEE_TABLE, 450, { CoffeeTableRenderer(it) }, ::CoffeeTableOpenAnimation, { CoffeeTablePanel() }),
    FurnitureModule(FurnitureKind.FRIDGE, 520, { FridgeRenderer(it) }, ::FridgeOpenAnimation, { FridgePanel() }),
    FurnitureModule(FurnitureKind.COFFEE_MAKER, 620, { CoffeeMakerRenderer(it) }, ::CoffeeMakerOpenAnimation, { CoffeeMakerPanel() }),
    FurnitureModule(FurnitureKind.STOVE, 560, { StoveRenderer(it) }, ::StoveOpenAnimation, { StovePanel() }),
    FurnitureModule(FurnitureKind.KITCHEN_COUNTER, 490, { KitchenCounterRenderer(it) }, ::KitchenCounterOpenAnimation, { KitchenCounterPanel() }),
    FurnitureModule(FurnitureKind.GAMING_PC, 540, { GamingPcRenderer(it) }, ::GamingPcOpenAnimation, { GamingPcPanel() }),
    FurnitureModule(FurnitureKind.ARCADE_CABINET, 600, { ArcadeCabinetRenderer(it) }, ::ArcadeCabinetOpenAnimation, { ArcadeCabinetPanel() }),
    FurnitureModule(FurnitureKind.STREAMING_DESK, 570, { StreamingDeskRenderer(it) }, ::StreamingDeskOpenAnimation, { StreamingDeskPanel() }),
    FurnitureModule(FurnitureKind.TROPHY_SHELF, 510, { TrophyShelfRenderer(it) }, ::TrophyShelfOpenAnimation, { TrophyShelfPanel() }),
    FurnitureModule(FurnitureKind.MINI_DIVA, 650, { MiniDivaRenderer(it) }, ::MiniDivaOpenAnimation, { MiniDivaPanel() }),
).associateBy(FurnitureModule::kind)

fun FurnitureKind.module(): FurnitureModule = modules.getValue(this)
