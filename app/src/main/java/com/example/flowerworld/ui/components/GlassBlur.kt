package com.example.flowerworld.ui.components

import android.view.ViewTreeObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

/** How much of the screen one pixel of the small copy covers: the smaller the copy, the softer and cheaper the blur. */
private val BlurPixel = 3.dp

/** How far the copies are shifted in each blur pass, in pixels of the small copy. */
private val BlurPasses = listOf(0.5f, 1.5f, 2.5f)

/** Pixels around the glass that are blurred too, so that its edges have real neighbors. */
private const val BlurMargin = 5

/**
 * What the glass of one screen shows blurred. The content is drawn small into an offscreen layer, blurred there and
 * stretched back. All of it happens on the GPU in the same frame, on every Android version (the system blur needs
 * Android 12), so the glass cannot lag behind the content.
 */
@Stable
internal class GlassSource(val layer: GraphicsLayer) {
    var position by mutableStateOf(Offset.Zero)

    /**
     * Grows when the content moves or changes. A list scrolls by moving the layers of its items and redraws nothing,
     * so the glass has to be told to take a new copy.
     */
    var version by mutableIntStateOf(0)
        private set

    private var ownFrame = false

    val scrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            if (consumed != Offset.Zero) version++
            return Offset.Zero
        }
    }

    /** Before every frame of the window: something was redrawn (a photo has loaded, a filter was applied). */
    fun onFrame() {
        // the frame that only refreshes the glass must not ask for one more, or drawing would never stop
        ownFrame = !ownFrame
        if (ownFrame) version++
    }
}

@Composable
internal fun rememberGlassSource(): GlassSource {
    val layer = rememberGraphicsLayer()
    val source = remember(layer) { GlassSource(layer) }
    val view = LocalView.current
    DisposableEffect(view, source) {
        val listener = ViewTreeObserver.OnPreDrawListener {
            source.onFrame()
            true
        }
        view.viewTreeObserver.addOnPreDrawListener(listener)
        onDispose { view.viewTreeObserver.removeOnPreDrawListener(listener) }
    }
    return source
}

/** Marks the content that is seen through the glass of [source]. */
internal fun Modifier.glassSource(source: GlassSource): Modifier = this
    .nestedScroll(source.scrollConnection)
    .onGloballyPositioned { source.position = it.positionInRoot() }
    .drawWithContent {
        source.layer.record { this@drawWithContent.drawContent() }
        drawLayer(source.layer)
    }

/** Draws the blurred content of [source] that lies behind this element, covered with [tint]; [base] is under it all. */
@Composable
internal fun Modifier.glassBlur(source: GlassSource, base: Color, tint: Color): Modifier {
    var position by remember { mutableStateOf(Offset.Zero) }
    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        // a layer of its own: a new copy redraws only the glass
        .graphicsLayer { clip = true }
        .drawWithCache {
            val pixel = BlurPixel.toPx()
            val smallSize = IntSize(
                ceil(size.width / pixel).toInt() + BlurMargin * 2,
                ceil(size.height / pixel).toInt() + BlurMargin * 2
            )
            // a copy of the content and one more for every pass
            val layers = List(BlurPasses.size + 1) {
                obtainGraphicsLayer().apply { compositingStrategy = CompositingStrategy.Offscreen }
            }
            onDrawBehind {
                // read here, so that every new version draws the glass again
                source.version
                val offset = source.position - position
                layers.first().record(size = smallSize) {
                    drawRect(base)
                    translate(BlurMargin.toFloat(), BlurMargin.toFloat()) {
                        scale(1f / pixel, pivot = Offset.Zero) {
                            translate(offset.x, offset.y) { drawLayer(source.layer) }
                        }
                    }
                }
                BlurPasses.forEachIndexed { index, distance ->
                    layers[index + 1].record(size = smallSize) { drawAverage(layers[index], distance) }
                }
                scale(pixel, pivot = Offset.Zero) {
                    translate(-BlurMargin.toFloat(), -BlurMargin.toFloat()) { drawLayer(layers.last()) }
                }
                drawRect(tint)
            }
        }
}

/** The average of four copies of [layer], each shifted by [distance] towards its own corner. */
private fun DrawScope.drawAverage(layer: GraphicsLayer, distance: Float) {
    // the unshifted copy keeps the edges, where the shifted ones have nothing to show, opaque
    drawLayer(layer)
    val shifts = listOf(
        Offset(-distance, -distance),
        Offset(distance, -distance),
        Offset(-distance, distance),
        Offset(distance, distance)
    )
    shifts.forEachIndexed { index, shift ->
        // each next copy is more transparent, which makes the weights of all four equal
        val paint = Paint().apply { alpha = 1f / (index + 1) }
        drawContext.canvas.saveLayer(Rect(Offset.Zero, size), paint)
        translate(shift.x, shift.y) { drawLayer(layer) }
        drawContext.canvas.restore()
    }
}
