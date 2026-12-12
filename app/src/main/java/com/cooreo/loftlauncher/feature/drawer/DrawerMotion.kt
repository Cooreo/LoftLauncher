package com.cooreo.loftlauncher.feature.drawer

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Velocity
import com.cooreo.loftlauncher.core.designsystem.GlassSpring
import kotlinx.coroutines.*

/** A single pixel offset shared by direct drag, nested scroll, back gestures and the settle spring. */
internal class DrawerMotion(
    val height: Float,
    private val density: Float,
    private val scope: CoroutineScope,
    private val dismiss: () -> Unit,
) {
    var y by mutableFloatStateOf(height)
        private set
    private var springJob: Job? = null
    private var exitVelocity = 0f

    fun setVisible(visible: Boolean) {
        settle(if (visible) 0f else height, exitVelocity)
        exitVelocity = 0f
    }

    private fun settle(target: Float, velocity: Float) {
        springJob?.cancel()
        if (target == y && velocity == 0f) return
        springJob = scope.launch {
            AnimationState(y, velocity).animateTo(target, GlassSpring) { y = value.coerceIn(0f, height) }
            y = target
        }
    }

    fun back(progress: Float) {
        springJob?.cancel()
        y = height * progress.coerceIn(0f, 1f) * .82f
    }

    fun move(delta: Float, atStart: Boolean = true): Float {
        val consumed = takeDelta(y, height, delta, atStart)
        if (consumed != 0f) {
            springJob?.cancel()
            y += consumed
        }
        return consumed
    }

    fun release(velocity: Float) {
        if (shouldDismiss(y / height, velocity / density)) {
            exitVelocity = velocity
            dismiss()
        } else settle(0f, velocity)
    }
}

internal fun Modifier.dragSheet(motion: DrawerMotion) = pointerInput(motion) {
    val tracker = VelocityTracker()
    var traveled = 0f
    detectVerticalDragGestures(
        onDragStart = { tracker.resetTracking(); traveled = 0f },
        onDragEnd = { motion.release(tracker.calculateVelocity().y) },
        onDragCancel = { motion.setVisible(true) },
    ) { change, delta ->
        traveled += delta
        tracker.addPosition(change.uptimeMillis, Offset(0f, traveled))
        motion.move(delta)
        change.consume()
    }
}

internal class DrawerScroll(private val motion: DrawerMotion, private val grid: LazyGridState) : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput) return Offset.Zero
        return Offset(0f, motion.move(available.y, !grid.canScrollBackward))
    }

    // A drag can reach the first row partway through the very same pointer event.
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (source == NestedScrollSource.UserInput && available.y > 0f) Offset(0f, motion.move(available.y)) else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (motion.y <= 0f) return Velocity.Zero
        motion.release(available.y)
        return Velocity(0f, available.y)
    }
}
