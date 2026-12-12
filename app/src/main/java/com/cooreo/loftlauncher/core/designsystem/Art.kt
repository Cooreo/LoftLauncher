package com.cooreo.loftlauncher.core.designsystem

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.cooreo.loftlauncher.core.model.Palette

fun rgb(hex: Int) = Color(0xff000000L or hex.toLong())
fun Color.light(t: Float = .22f) = lerp(this, Color.White, t)
fun Color.dark(t: Float = .22f) = lerp(this, Color.Black, t)
fun Color.a(t: Float) = copy(alpha = t)

data class Ink(
    val wall: Color, val floor: Color, val wood: Color, val trim: Color, val fabric: Color,
    val accent: Color, val shade: Color, val glow: Color, val night: Boolean = false,
)

fun inkOf(wall: Int, floor: Int, wood: Int, trim: Int, fabric: Int, accent: Int, shade: Int, glow: Int, night: Boolean = false) =
    Ink(rgb(wall), rgb(floor), rgb(wood), rgb(trim), rgb(fabric), rgb(accent), rgb(shade), rgb(glow), night)

fun Palette.ink(): Ink = when (this) {
    Palette.SAGE -> inkOf(0xb2c3ae,0x956f56,0xc79a71,0xffeccf,0x618a7c,0xe8ad74,0x263b3c,0xffdb95)
    Palette.EMBER -> inkOf(0xb16955,0x733e38,0xa86143,0xffd9ae,0x88394a,0xf4ab53,0x352235,0xffab55)
    Palette.SAPPHIRE -> inkOf(0x222a58,0x25304f,0x4c4c77,0xcdd8ff,0x667ae8,0x62e9ec,0x0b122e,0x67bdff,true)
    Palette.MIDNIGHT -> inkOf(0x273248,0x332e46,0x79554f,0xfbe4c8,0x556f99,0xe58875,0x0d1424,0xffbb71,true)
    Palette.FOREST -> inkOf(0x153936,0x24322b,0x7d5940,0xd0dabb,0x43836b,0xd9925b,0x081e22,0xffcc74,true)
    Palette.OLED -> inkOf(0x000000,0x030307,0x26232e,0xbab5bd,0x303549,0xa9675d,0x08070c,0xe7a064,true)
    Palette.ROSE -> inkOf(0xf5c2ca,0xc7867c,0xb97964,0xffede4,0xd67e9a,0xffb7a6,0x6a384a,0xffce98)
    Palette.BLUE -> inkOf(0xc1daef,0x9aa3b3,0xc08c75,0xfff1df,0x799ece,0xeaa797,0x304060,0x9fedff)
    Palette.LAVENDER -> inkOf(0x514068,0x38314f,0x846074,0xf6e3ff,0x9877bc,0xf3a0bf,0x241930,0xeeb8ff,true)
    Palette.LINEN -> inkOf(0xe7c8aa,0xb7815a,0xbf7850,0xffedce,0x63969a,0xef976b,0x493039,0xffcb73)
}

/** All art coordinates are logical, with paths rasterized directly at the destination resolution. */
fun DrawScope.art(ink: Ink, width: Float = 100f, height: Float = 100f, block: Art.() -> Unit) {
    scale(size.width / width, size.height / height, Offset.Zero) { Art(this, ink).block() }
}

class Art(val d: DrawScope, val p: Ink) {
    private fun point(x: Number, y: Number) = Offset(x.toFloat(), y.toFloat())
    private fun dim(w: Number, h: Number) = Size(w.toFloat(), h.toFloat())

    fun rect(x: Number, y: Number, w: Number, h: Number, c: Color, radius: Number = 0) =
        d.drawRoundRect(c, point(x,y), dim(w,h), CornerRadius(radius.toFloat()))

    fun grad(x: Number, y: Number, w: Number, h: Number, top: Color, bottom: Color, r: Number = 0) {
        d.drawRoundRect(Brush.verticalGradient(listOf(top, bottom), y.toFloat(), y.toFloat() + h.toFloat()),
            point(x,y), dim(w,h), CornerRadius(r.toFloat()))
    }

    fun outline(x: Number, y: Number, w: Number, h: Number, c: Color, radius: Number = 0, weight: Float = 1f) =
        d.drawRoundRect(c, point(x,y), dim(w,h), CornerRadius(radius.toFloat()), style = Stroke(weight))

    fun tile(x: Int, y: Int, w: Int, h: Int, c: Color, r: Int = 2) {
        rect(x, y + 2, w, h, p.shade.a(.48f), r)
        grad(x,y,w,h,c.light(.13f),c.dark(.18f),r)
        line(x+r, y+1, x+w-r, y+1, Color.White.a(.42f), .8f)
        outline(x,y,w,h,p.shade.a(.57f),r,.7f)
    }

    fun oval(x: Number, y: Number, w: Number, h: Number, c: Color) = d.drawOval(c, point(x,y), dim(w,h))
    fun dot(x: Number, y: Number, radius: Number, c: Color) = d.drawCircle(c, radius.toFloat(), point(x,y))
    fun ring(x: Number, y: Number, radius: Number, c: Color, weight: Float = 1f) =
        d.drawCircle(c, radius.toFloat(), point(x,y), style = Stroke(weight))
    fun line(x: Number, y: Number, u: Number, v: Number, c: Color, weight: Float = 1f) =
        d.drawLine(c, point(x,y), point(u,v), weight, StrokeCap.Round)
    fun arc(x: Number, y: Number, w: Number, h: Number, start: Float, sweep: Float, c: Color, weight: Float = 1f) =
        d.drawArc(c, start, sweep, false, point(x,y), dim(w,h), style = Stroke(weight, cap = StrokeCap.Round))

    fun poly(c: Color, vararg xy: Int) {
        val path = Path().apply {
            moveTo(xy[0].toFloat(), xy[1].toFloat())
            for (i in 2 until xy.size step 2) lineTo(xy[i].toFloat(), xy[i + 1].toFloat())
            close()
        }
        d.drawPath(path, c)
    }

    fun rotateAt(degrees: Float, x: Number, y: Number, draw: Art.() -> Unit) {
        d.rotate(degrees, point(x,y)) { draw() }
    }
    fun move(x: Number, y: Number, draw: Art.() -> Unit) {
        d.translate(x.toFloat(), y.toFloat()) { draw() }
    }
    fun stretch(sx: Float, sy: Float, x: Number, y: Number, draw: Art.() -> Unit) {
        d.scale(sx, sy, point(x,y)) { draw() }
    }

    fun bloom(x: Number, y: Number, radius: Number, c: Color = p.glow) {
        val center = point(x,y)
        val r = radius.toFloat()
        d.drawCircle(Brush.radialGradient(listOf(c, c.a(c.alpha * .28f), Color.Transparent), center, r), r, center)
    }

    fun cone(x: Int, y: Int, spread: Int, length: Int, c: Color = p.glow) {
        val path = Path().apply {
            moveTo(x - spread * .14f,y.toFloat()); lineTo(x + spread * .14f,y.toFloat())
            lineTo((x+spread).toFloat(),(y+length).toFloat()); lineTo((x-spread).toFloat(),(y+length).toFloat()); close()
        }
        d.drawPath(path, Brush.verticalGradient(listOf(c, Color.Transparent), y.toFloat(), (y+length).toFloat()))
    }

    fun filament(x: Int, y: Int, r: Int, c: Color = p.glow) {
        bloom(x,y,r*6,c.a(.44f)); bloom(x,y,r*3,c.a(.78f))
        dot(x,y,r,c); dot(x,y,r*.6f,c.light(.85f))
    }
}
