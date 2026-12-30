package com.example.flowerworld.ui.labels

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/** The name as the start of a line: with a capital letter. */
@Composable
internal fun capitalized(@StringRes name: Int): String = stringResource(name).replaceFirstChar(Char::uppercase)
