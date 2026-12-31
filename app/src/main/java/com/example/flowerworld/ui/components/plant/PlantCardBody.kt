package com.example.flowerworld.ui.components.plant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.model.WateringState
import com.example.flowerworld.ui.components.AppPhotoBox
import com.example.flowerworld.ui.components.MenuCardHeight
import com.example.flowerworld.ui.theme.AlertWarning
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.TextPrimary

private val WateredButtonSize = 34.dp
private val WateredIconSize = 20.dp

/**
 * Inside of a [AppMenuCard] row: the latest photo on the left; on the right the plant's [heading] pinned
 * to the top, [middleText] under it and [bottomText] pinned to the bottom (nothing where a text is null).
 * With [onWateredClick] there is a water drop button in the bottom right corner that marks the plant as watered;
 * its color shows how urgent that is at [nowMillis].
 */
@Composable
fun RowScope.PlantCardBody(
    plant: Plant,
    heading: PlantHeading,
    bottomText: AnnotatedString?,
    middleText: String? = null,
    nowMillis: Long = 0L,
    onWateredClick: (() -> Unit)? = null
) {
    AppPhotoBox(
        photoUri = plant.latestPhoto,
        contentDescription = plant.headingText(PlantHeading.Name),
        placeholder = Icons.Filled.Eco,
        placeholderTint = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .size(MenuCardHeight)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    )
    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = plant.headingText(heading).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // the heading is above the button and may be as wide as the card, the other texts are next to it
            val besideButton = Modifier.padding(end = if (onWateredClick != null) WateredButtonSize else 0.dp)
            if (middleText != null) CardText(AnnotatedString(middleText), besideButton)
            if (bottomText != null) CardText(bottomText, besideButton)
        }
        if (onWateredClick != null) {
            WateredButton(
                state = plant.wateringState(nowMillis),
                onClick = onWateredClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Dimens.CardRowSpacing, bottom = Dimens.CardRowSpacing)
            )
        }
    }
}

@Composable
private fun CardText(text: AnnotatedString, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/** The color tells how urgent the watering is: green, yellow when it is soon, red when it is overdue. */
@Composable
private fun WateredButton(state: WateringState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (container, content) = when (state) {
        WateringState.Fine -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        WateringState.Soon -> AlertWarning to TextPrimary
        WateringState.Overdue -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
    }
    FilledIconButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = container, contentColor = content),
        modifier = modifier.size(WateredButtonSize)
    ) {
        Icon(
            imageVector = Icons.Filled.WaterDrop,
            contentDescription = stringResource(R.string.action_watered),
            modifier = Modifier.size(WateredIconSize)
        )
    }
}
