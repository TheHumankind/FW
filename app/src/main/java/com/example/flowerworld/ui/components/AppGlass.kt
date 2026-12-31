package com.example.flowerworld.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private const val GlassTintAlpha = 0.4f
private val GlassElevation = 6.dp

/** What the glass surfaces of the current [AppGlassScreen] blur; null outside of one. */
private val LocalGlassSource = staticCompositionLocalOf<GlassSource?> { null }

/**
 * Full screen whose [content] scrolls under glass bars. [content] gets the space the bars take and must use it
 * as its own padding, so that nothing stays hidden. The bars and the button handle the system insets themselves;
 * [modifier] is applied inside the background, like in [AppScreen].
 */
@Composable
fun AppGlassScreen(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val glassSource = rememberGlassSource()
    CompositionLocalProvider(LocalGlassSource provides glassSource) {
        Scaffold(
            modifier = Modifier.background(MaterialTheme.colorScheme.background).then(modifier),
            topBar = topBar,
            bottomBar = bottomBar,
            floatingActionButton = floatingButton,
            // the middle covers the least: values are on the left of the rows, pencils and arrows on the right
            floatingActionButtonPosition = FabPosition.Center,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets(0)
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().glassSource(glassSource)) {
                content(padding)
            }
        }
    }
}

/** Frosted glass: the content of the [AppGlassScreen] shows through blurred. Without one it is a plain surface. */
@Composable
fun Modifier.glass(): Modifier {
    val surface = MaterialTheme.colorScheme.surface
    val source = LocalGlassSource.current ?: return background(surface)
    return glassBlur(source, base = surface, tint = surface.copy(alpha = GlassTintAlpha))
}

/** A [glass] panel of the given [shape] that floats over the content: with a border and a soft shadow. */
@Composable
fun Modifier.floatingGlass(shape: Shape): Modifier =
    shadow(GlassElevation, shape)
        .clip(shape)
        .glass()
        .border(appBorder(), shape)

/**
 * A solid white panel or button that floats over the content. For what has to stay readable over anything, and for
 * what is a part of the content of an [AppGlassScreen]: glass cannot blur the content it belongs to.
 */
@Composable
fun Modifier.floatingSurface(shape: Shape): Modifier =
    shadow(GlassElevation, shape)
        .background(MaterialTheme.colorScheme.surface, shape)
        .border(appBorder(), shape)
        .clip(shape)

/** The thin border of cards and glass panels. */
@Composable
internal fun appBorder(): BorderStroke = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outlineVariant)

@Preview(showBackground = true)
@Composable
private fun AppGlassScreenPreview() {
    FlowerWorldTheme {
        AppGlassScreen(
            floatingButton = { Box(Modifier.size(48.dp).floatingGlass(MaterialTheme.shapes.large)) }
        ) { padding ->
            Text("Content", modifier = Modifier.padding(padding))
        }
    }
}
