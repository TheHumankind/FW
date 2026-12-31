package com.example.flowerworld.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private val ButtonSize = 52.dp
private val ButtonIconSize = 24.dp

/** How far the panel reaches behind the footer, so that its rounded corners leave no gaps. */
private val FooterOverlap = 12.dp

/**
 * The filters of a footer tab, floating over its list: a button on the right opens a panel with [filters], which slides
 * out of the footer and covers the buttons; a button on the left resets them while [isActive].
 *
 * @param title heading of the panel and description of the button that opens it.
 * @param isEnabled false when there is nothing to filter: only [mainButton] is left.
 * @param isActive whether some filter hides a part of the list.
 * @param bottomPadding the space the footer takes.
 * @param showHeader false leaves only [filters] in the panel, to save space.
 * @param mainButton the main action of the tab, in the middle between the other buttons.
 */
@Composable
fun AppFilterControls(
    title: String,
    isOpen: Boolean,
    isActive: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    showHeader: Boolean = true,
    mainButton: (@Composable () -> Unit)? = null,
    filters: @Composable ColumnScope.() -> Unit
) {
    val isPanelVisible = isOpen && isEnabled
    val panel = updateTransition(isPanelVisible, label = "filterPanel")
    // once the panel covers the side buttons they are taken away, or their shadows would stick out at its edges
    val showSideButtons = isEnabled && !(panel.currentState && panel.targetState)
    BackHandler(enabled = isPanelVisible, onBack = onToggle)
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = Dimens.ListPadding),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (isEnabled || mainButton != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.ListItemSpacing, bottom = bottomPadding + Dimens.ListItemSpacing)
                    .heightIn(min = ButtonSize)
            ) {
                if (showSideButtons && isActive) {
                    SurfaceButton(
                        icon = Icons.Filled.FilterListOff,
                        contentDescription = stringResource(R.string.filters_reset),
                        onClick = onReset,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                }
                if (mainButton != null) Box(Modifier.align(Alignment.Center)) { mainButton() }
                if (showSideButtons) {
                    FilterButton(title, isActive, onClick = onToggle, modifier = Modifier.align(Alignment.CenterEnd))
                }
            }
        }
        panel.AnimatedVisibility(
            visible = { it },
            // the lower edge stays behind the footer, so the panel seems to come out of it
            enter = expandVertically(expandFrom = Alignment.Top),
            exit = shrinkVertically(shrinkTowards = Alignment.Top),
            // no footer while the keyboard is open
            modifier = Modifier.padding(bottom = (bottomPadding - FooterMargin - FooterOverlap).coerceAtLeast(0.dp))
        ) {
            FilterPanel(isAboveFooter = bottomPadding > 0.dp) {
                if (showHeader) PanelHeader(title, isActive, onReset, onHideClick = onToggle)
                filters()
            }
        }
    }
}

/** A filled button that floats over a list, e.g. "Add plant". */
@Composable
fun AppFloatingButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledIconButton(onClick = onClick, shape = MaterialTheme.shapes.large, modifier = modifier.size(ButtonSize)) {
        Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(ButtonIconSize))
    }
}

/** Opens the filters; filled while some filter is on, so a shortened list is not a surprise. */
@Composable
private fun FilterButton(
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isActive) {
        AppFloatingButton(Icons.Filled.FilterList, contentDescription, onClick, modifier)
    } else {
        SurfaceButton(Icons.Filled.FilterList, contentDescription, onClick, modifier)
    }
}

@Composable
private fun SurfaceButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        size = ButtonSize,
        iconSize = ButtonIconSize,
        modifier = modifier.floatingSurface(MaterialTheme.shapes.large)
    )
}

@Composable
private fun FilterPanel(isAboveFooter: Boolean, content: @Composable ColumnScope.() -> Unit) {
    val square = CornerSize(0.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .floatingSurface(MaterialTheme.shapes.large.copy(bottomStart = square, bottomEnd = square))
            // a tap between the filters must not reach what is behind the panel
            .pointerInput(Unit) { detectTapGestures {} }
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ListPadding)
            .padding(bottom = if (isAboveFooter) FooterOverlap else 0.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing),
        content = content
    )
}

@Composable
private fun PanelHeader(title: String, isActive: Boolean, onReset: () -> Unit, onHideClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (isActive) {
            AppIconButton(
                icon = Icons.Filled.FilterListOff,
                contentDescription = stringResource(R.string.filters_reset),
                onClick = onReset,
                iconSize = ButtonIconSize
            )
        }
        AppIconButton(
            icon = Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(R.string.filters_hide),
            onClick = onHideClick,
            iconSize = ButtonIconSize
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppFilterControlsPreview() {
    FlowerWorldTheme {
        AppFilterControls(
            title = "Filters",
            isOpen = true,
            isActive = true,
            onToggle = {},
            onReset = {},
            bottomPadding = 0.dp
        ) {
            AppFilterChip(text = "Safe for pets", selected = true, onClick = {})
        }
    }
}
