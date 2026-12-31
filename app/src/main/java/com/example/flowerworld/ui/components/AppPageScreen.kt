package com.example.flowerworld.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * A scrolling page made of [AppSection]s under a glass top bar with [title] and a back button. [button] is the main
 * action of the page, pinned to the bottom on glass; it gets the modifier that places it.
 */
@Composable
fun AppPageScreen(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    button: (@Composable (Modifier) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    AppGlassScreen(
        modifier = modifier,
        topBar = { AppTopBar(title = title, onBackClick = onBackClick) },
        bottomBar = { if (button != null) PageButtonBar(button) }
    ) { bars ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bars)
                .then(if (button == null) Modifier.navigationBarsPadding() else Modifier)
                .padding(Dimens.ListPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing),
            content = content
        )
    }
}

@Composable
private fun PageButtonBar(button: @Composable (Modifier) -> Unit) {
    Column(modifier = Modifier.glass()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        button(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ListPadding, vertical = Dimens.CardPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppPageScreenPreview() {
    FlowerWorldTheme {
        AppPageScreen(
            title = "Monstera",
            onBackClick = {},
            button = { AppButton(text = "Add", onClick = {}, modifier = it) }
        ) {
            AppSection(title = "Watering") { Text("Every 7 days") }
        }
    }
}
