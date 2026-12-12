package com.cooreo.loftlauncher.core.designsystem

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val Ice = Color(0xffa2f1de)
val Mist = Color(0xffd4dce7)
val Coral = Color(0xffffaa9e)
val GlassSpring = spring<Float>(dampingRatio = .77f, stiffness = 390f)

@Composable
fun LoftTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Ice, onPrimary = Color(0xff0b342c), secondary = Color(0xfffbd6b0),
            background = Color(0xff161823), onSurface = Color.White, onBackground = Color.White,
            surface = Color(0xff272a36), onSurfaceVariant = Mist, error = Coral,
        ),
        content = content,
    )
}

/** A display list, not a bitmap readback. Record below overlays so lenses never sample themselves. */
class Scene(val layer: GraphicsLayer) {
    var origin by mutableStateOf(Offset.Zero)
    var windowOrigin by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberScene(): Scene {
    val layer = rememberGraphicsLayer()
    return remember(layer) { Scene(layer) }
}

val LocalScene = staticCompositionLocalOf<Scene?> { null }

fun Modifier.recordScene(scene: Scene) = onGloballyPositioned { scene.origin = it.positionInRoot(); scene.windowOrigin = it.positionInWindow() }
    .drawWithContent {
        scene.layer.record { this@drawWithContent.drawContent() }
        drawLayer(scene.layer)
    }

/** Refract only the artwork. Text, icons and highlight strokes are separate sharp draw commands. */
@RequiresApi(33)
private class Lens {
    private val shader = RuntimeShader("""
        uniform shader scene;
        uniform float2 extent;
        uniform float radius;
        half4 main(float2 xy) {
            float2 center = extent * 0.5;
            float2 delta = xy - center;
            float2 q = abs(delta) - center + radius;
            float2 corner = max(q, float2(0.0));
            float edge = radius - length(corner) - min(max(q.x,q.y),0.0);
            float rim = 1.0 - smoothstep(0.0, max(2.0, radius * 0.54), edge);
            float2 n = sign(delta) * corner / max(1.0,length(corner));
            float2 uv = center + delta * (0.958 + 0.018 * rim) - n * rim * 3.1;
            float2 dispersion = n * rim * 1.45;
            half4 pixel = scene.eval(uv);
            return half4(scene.eval(uv + dispersion).r, pixel.g, scene.eval(uv - dispersion).b, pixel.a);
        }
    """.trimIndent())
    private var last = Size.Zero
    private var cached: RenderEffect? = null
    fun effect(size: Size, radius: Float): RenderEffect? {
        if (size == last || size.isEmpty()) return cached
        last = size
        shader.setFloatUniform("extent", size.width, size.height)
        shader.setFloatUniform("radius", radius.coerceAtMost(size.minDimension / 2f))
        cached = android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "scene").asComposeRenderEffect()
        return cached
    }
}

@Composable
private fun RefractedScene(source: Scene, radius: Dp, modifier: Modifier) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    val lens = remember(radius) { if (Build.VERSION.SDK_INT >= 33) runCatching { Lens() }.getOrNull() else null }
    Box(modifier.onGloballyPositioned { offset = it.positionInRoot() - source.origin }
        .graphicsLayer {
            clip = true
            if (Build.VERSION.SDK_INT >= 33 && lens != null) {
                renderEffect = lens.effect(size, radius.toPx())
            } else {
                scaleX = 1.04f
                scaleY = 1.04f
            }
        }.drawBehind { translate(-offset.x, -offset.y) { drawLayer(source.layer) } })
}

@Composable
fun Glass(
    modifier: Modifier = Modifier,
    radius: Dp = 26.dp,
    lens: Boolean = true,
    tint: Color = Color(0xff111524),
    opacity: Float = .72f,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val scene = LocalScene.current
    Box(modifier.shadow(if (lens) 15.dp else 3.dp, shape, clip = false).clip(shape)
        .drawWithCache {
            val r = CornerRadius(radius.toPx().coerceAtMost(size.minDimension / 2))
            val rim = Brush.linearGradient(listOf(
                Color.White.copy(.93f), Color.White.copy(.19f), Color(0x448b9ad2), Ice.copy(.63f),
            ))
            val lip = Brush.verticalGradient(listOf(Color.White.copy(.11f), Color.Transparent, Color.Black.copy(.15f)))
            onDrawWithContent {
                drawContent()
                drawRoundRect(lip, cornerRadius = r, style = Stroke(5f))
                // A physical pixel, independent of density or drawer zoom.
                drawRoundRect(rim, Offset(.5f, .5f), Size((size.width - 1).coerceAtLeast(0f), (size.height - 1).coerceAtLeast(0f)), r, style = Stroke(1f))
            }
        }) {
        if (lens && scene != null) RefractedScene(scene, radius, Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(
            lerp(tint, Color.White, .125f).copy(alpha = opacity), tint.copy(alpha = (opacity + .085f).coerceAtMost(1f)),
            lerp(tint, Ice, .055f).copy(alpha = opacity),
        ))))
        content()
    }
}
