package com.example.flowerworld.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val DateOnly = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
private val DateAndTime = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
private val TimeOnly = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

/** The locale of the app: it follows the language chosen in the settings, not the device one. */
@Composable
fun appLocale(): Locale = LocalConfiguration.current.locales[0]

/** [epochMillis] as a date in the language of the app and the user's time zone, e.g. "Nov 4, 2026". */
@Composable
fun formatDate(epochMillis: Long): String = format(DateOnly, epochMillis)

/** [epochMillis] as a date and time in the language of the app and the user's time zone, e.g. "Nov 4, 2026, 8:49 PM". */
@Composable
fun formatDateTime(epochMillis: Long): String = format(DateAndTime, epochMillis)

/** [time] of day in the language of the app, e.g. "9:00 AM". */
@Composable
fun formatTime(time: LocalTime): String = time.format(TimeOnly.withLocale(appLocale()))

@Composable
private fun format(formatter: DateTimeFormatter, epochMillis: Long): String =
    formatter.withLocale(appLocale()).withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(epochMillis))
