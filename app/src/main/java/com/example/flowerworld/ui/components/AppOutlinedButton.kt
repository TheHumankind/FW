package com.example.flowerworld.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** Opacity of a disabled border, the same as Material gives to disabled text. */
private const val DisabledAlpha = 0.38f

/** A secondary action next to or instead of an [AppButton]: a border and no fill. */
@Composable
fun AppOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            Dimens.BorderWidth,
            MaterialTheme.colorScheme.primary.let { if (enabled) it else it.copy(alpha = DisabledAlpha) }
        ),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(text = text, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true)
@Composable
private fun AppOutlinedButtonPreview() {
    FlowerWorldTheme {
        AppOutlinedButton(text = "Cancel", onClick = {})
    }
}
