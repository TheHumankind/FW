package com.example.flowerworld.ui.components.plant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.ui.components.AppPhotoBox
import com.example.flowerworld.ui.components.MenuCardHeight

/**
 * Inside of a [AppMenuCard] row: the latest photo on the left; on the right the plant's [heading] pinned
 * to the top, [middleText] under it and [bottomText] pinned to the bottom (nothing where a text is null).
 */
@Composable
fun RowScope.PlantCardBody(
    plant: Plant,
    heading: PlantHeading,
    bottomText: AnnotatedString?,
    middleText: String? = null
) {
    AppPhotoBox(
        photoUri = plant.latestPhoto,
        contentDescription = plant.name,
        placeholder = Icons.Filled.Eco,
        placeholderTint = MaterialTheme.colorScheme.onSecondary,
        modifier = Modifier
            .size(MenuCardHeight)
            .background(MaterialTheme.colorScheme.secondary)
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = plant.headingText(heading).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (middleText != null) {
            Text(
                text = middleText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (bottomText != null) {
            Text(
                text = bottomText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
