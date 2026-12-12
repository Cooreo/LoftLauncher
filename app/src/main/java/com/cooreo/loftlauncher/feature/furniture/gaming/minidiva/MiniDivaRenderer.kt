package com.cooreo.loftlauncher.feature.furniture.gaming.minidiva

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import com.cooreo.loftlauncher.core.model.Palette

@Composable
internal fun MiniDivaRenderer(state: Artwork) = Illustration(state) {
    val t=state.pose.part
    val blue = state.room.palette in setOf(Palette.BLUE, Palette.SAPPHIRE, Palette.MIDNIGHT)
    val teal=rgb(0x10cbbf)
    val cyan=rgb(0x62f4ff)
    val shell=rgb(0x243155)
    // A tiny porcelain space singer, with a star visor and translucent comet tails.
    if (blue) { bloom(50,88,49,cyan.a(.56f)); cone(50,78,35,23,cyan.a(.5f)) }
    oval(9,86,82,13,shell); oval(9,82,82,14,cyan.a(if (blue) .83f else .28f))
    arc(11,82,78,12,0f,360f,Color.White.a(.84f),1.3f)
    for (i in listOf(-1,1)) stretch(i.toFloat(),1f,50,50) {
        rotateAt(-14f*t,74,27) {
            bloom(82,42,20,teal.a(.69f)); oval(67,19,23,47,teal); oval(75,39,19,35,teal.dark(.2f))
            arc(62,21,28,47,287f,117f,cyan,2.7f); dot(85,72,4,cyan)
        }
        line(57,68,59,84,shell,7f); oval(55,79,13,8,p.trim)
        line(61,53,72,45-10*t,p.trim,6f); dot(73,44-10*t,4,Coral)
    }
    tile(32,42,36,27,p.trim,9); poly(shell,39,49,61,49,71,71,29,71)
    heart(50,60,Coral); oval(23,4,54,46,p.trim); oval(27,12,46,33,shell)
    arc(17,3,66,56,185f,170f,cyan,4f); tile(15,22,10,15,cyan,4); tile(75,22,10,15,cyan,4)
    dot(41,27,3.3f,cyan); poly(p.glow,59,20,61,25,67,27,61,29,59,34,57,29,51,27,57,25)
    arc(46,30,9,7,13f,150f,Color.White,1.6f); line(76,32,65,40,cyan,1.6f); dot(64,40,2,p.trim)
}
