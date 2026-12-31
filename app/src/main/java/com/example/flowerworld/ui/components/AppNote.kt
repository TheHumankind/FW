package com.example.flowerworld.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** Small secondary text: the source of the data, a disclaimer. */
@Composable
fun AppNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun AppNotePreview() {
    FlowerWorldTheme {
        AppNote(text = "Collected from public sources")
    }
}
