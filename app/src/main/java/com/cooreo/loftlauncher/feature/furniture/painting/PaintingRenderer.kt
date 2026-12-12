package com.cooreo.loftlauncher.feature.furniture.painting

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.cooreo.loftlauncher.core.system.rememberPhoto

@Composable
internal fun PaintingRenderer(state: Artwork) {
    val image = rememberPhoto(state.item.photo)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Illustration(state) {
            tile(2,2,96,95,p.wood,2)
            poly(p.wood.light(.34f),3,3,97,3,88,11,12,11)
            poly(p.wood.dark(.38f),97,3,97,96,88,88,88,11)
            poly(p.wood.dark(.23f),3,96,97,96,88,88,12,88)
            outline(7,7,86,85,p.glow,0,1.4f); rect(11,11,78,77,p.trim)
            grad(17,17,66,65,rgb(0x678b9c),rgb(0xf5c38f))
            dot(60,40,12,rgb(0xffe5ac))
            poly(rgb(0xc57369),17,60,34,41,63,68,83,53,83,82,17,82)
            poly(rgb(0x39546a),17,69,42,57,61,70,83,60,83,82,17,82)
            repeat(5) { i -> line(21+i*4,73+i*2,52+i*4,73+i*2,p.trim.a(.6f),.6f) }
            for (i in 0..2) { val x=25+i*9; arc(x,26+i*3,6,5,200f,120f,p.shade); arc(x+6,26+i*3,6,5,220f,120f,p.shade) }
        }
        if (image != null) Image(image, null, Modifier.padding(start = maxWidth*.17f, top = maxHeight*.17f)
            .size(maxWidth*.66f,maxHeight*.65f), contentScale = ContentScale.Crop)
        Illustration(state) {
            outline(17,17,66,65,p.shade.a(.54f),0,1f)
            poly(Color.White.a(.15f),11,11,54,11,19,88,11,88)
            poly(Color.White.a(.09f),59,11,63,11,28,88,24,88)
            if (state.pose.part > 0f) bloom(15+70*state.pose.part,28,21,p.trim.a(.32f))
        }
    }
}
