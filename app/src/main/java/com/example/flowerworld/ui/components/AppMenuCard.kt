package com.example.flowerworld.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** Height of every plant card; the square photo on the left is as wide as the card is high. */
val MenuCardHeight = 88.dp

private val CardShape = RoundedCornerShape(12.dp)

/**
 * Shell of a plant card: a rounded row on the primary container color.
 * Tap calls [onClick]; a long press opens a small menu with [menu], see [AppMenuBox].
 */
@Composable
fun AppMenuCard(
    onClick: () -> Unit,
    menu: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    AppMenuBox(
        menu = menu,
        onClick = onClick,
        modifier = modifier
            .height(MenuCardHeight)
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

@Preview(showBackground = true)
@Composable
private fun AppMenuCardPreview() {
    FlowerWorldTheme {
        AppMenuCard(onClick = {}, menu = {}) {
            Text("Card")
        }
    }
}
