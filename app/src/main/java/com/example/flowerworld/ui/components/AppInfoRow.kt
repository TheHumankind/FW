package com.example.flowerworld.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private val EditIconSize = 20.dp

/**
 * A row of an [AppCard] without padding: a small [label] (null when the section title says it all) with its [value]
 * underneath. With [onEditClick] the row has a pencil, and a tap anywhere on it edits the value.
 */
@Composable
fun AppInfoRow(
    label: String?,
    value: String,
    modifier: Modifier = Modifier,
    onEditClick: (() -> Unit)? = null
) {
    val editLabel = stringResource(R.string.edit)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onEditClick != null) {
                    Modifier.clickable(onClickLabel = editLabel, role = Role.Button, onClick = onEditClick)
                } else {
                    Modifier
                }
            )
            .padding(Dimens.CardPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.CardPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
        if (onEditClick != null) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = editLabel,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(EditIconSize)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppInfoRowPreview() {
    FlowerWorldTheme {
        AppCard(contentPadding = PaddingValues()) {
            AppInfoRow(label = "Name", value = "Kate", onEditClick = {})
        }
    }
}
