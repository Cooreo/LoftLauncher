package com.cooreo.loftlauncher.feature.furniture.trashcan

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import com.cooreo.loftlauncher.core.model.Architecture

@Composable
internal fun TrashCanRenderer(state: Artwork) = Illustration(state) {
    val lid = state.pose.part
    oval(1,85,99,13,p.shade.a(.29f))
    if (state.room.style == Architecture.VOXEL) {
        val iron = rgb(0x414454)
        rect(9,25,82,60,iron); rect(9,35,10,58,iron.dark()); rect(81,35,10,58,iron.dark())
        rect(4,17,92,15,iron.light()); rect(8,19,84,7,iron.dark(.62f)); rect(13,21,74,4,Ice)
        repeat(5) { i -> rect(16+i*14,39+i%2*21,12,11,iron.light(.09f)) }
        if (lid>0f) repeat(4) { i -> rect(16+i*19,22-lid*(20+i*6),9,6,Ice.a(lid)) }
    } else {
        val metal = p.fabric.dark(.19f)
        poly(metal, 10,24,90,24,81,88,19,88); oval(19,80,62,12,metal.dark(.25f))
        for (i in 0..6) {
            line(19+10*i,32,27+8*i,81,metal.dark(.33f),3.2f)
            line(20+10*i,33,28+8*i,81,p.trim.a(.36f),1.4f)
        }
        oval(8,16,84,18,p.shade); oval(12,18,76,13,Color.Black.a(.56f))
        if (lid > 0f) move(0,-11*lid) { poly(p.trim,21,29,22,17,35,19,44,13,64,26,78,19,73,30) }
        rotateAt(-77f*lid,9,24) {
            tile(36,4,28,15,metal,4); rect(41,8,18,7,p.shade,2)
            oval(6,11,88,21,metal.dark()); oval(6,9,88,17,metal.light(.27f))
            tile(3,19,94,8,metal,4)
        }
        tile(36,84,28,8,p.trim,3)
    }
}
