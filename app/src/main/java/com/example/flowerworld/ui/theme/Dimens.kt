package com.example.flowerworld.ui.theme

import androidx.compose.ui.unit.dp

/** Spacing and corner radii shared by the whole app. */
object Dimens {
    /** Left and right padding of a centered column (welcome, login). */
    val ScreenHorizontalPadding = 32.dp

    /** Padding around scrolling lists and pages. */
    val ListPadding = 16.dp

    /** Gap between list items and between the fields of one section. */
    val ListItemSpacing = 12.dp

    /** Gap between the title of a section and its content. */
    val SectionTitleSpacing = 12.dp

    /** Gap between sections: always twice the gap under a title, so a title clearly belongs to what is below it. */
    val SectionSpacing = SectionTitleSpacing * 2

    /** Padding inside a card. */
    val CardPadding = 12.dp

    /** Gap between the rows inside a card. */
    val CardRowSpacing = 8.dp

    /** Height of the light shadow under the cards of the user's plants. */
    val CardElevation = 3.dp

    /** Thickness of the borders of cards, buttons and glass surfaces. */
    val BorderWidth = 1.dp

    /** Corner radii: chips and menus, then buttons and fields, then cards, dialogs and bars. Use them through `MaterialTheme.shapes`. */
    val CornerSmall = 4.dp
    val CornerMedium = 6.dp
    val CornerLarge = 8.dp
}
