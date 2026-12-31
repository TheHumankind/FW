package com.example.flowerworld.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** Look of every card: white, outlined with a thin border. */
@Composable
internal fun Modifier.cardSurface(): Modifier {
    val shape = MaterialTheme.shapes.large
    return clip(shape)
        .background(MaterialTheme.colorScheme.surface)
        .border(appBorder(), shape)
}

/** A card with a column of [content]; with [onClick] the whole card is a button. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(Dimens.CardPadding),
    spacing: Dp = Dimens.CardRowSpacing,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardSurface()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )
}

/** A thin line between the rows of an [AppCard]. */
@Composable
fun AppRowDivider() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

@Preview(showBackground = true)
@Composable
private fun AppCardPreview() {
    FlowerWorldTheme {
        AppCard { Text("Card") }
    }
}
