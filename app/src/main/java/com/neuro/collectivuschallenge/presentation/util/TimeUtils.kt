package com.neuro.collectivuschallenge.presentation.util

import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val usFormatter =
    DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a", Locale.US)

fun ZonedDateTime.toUiString(): String {
    return this.format(usFormatter)
}

fun ZonedDateTime.toRelativeTime(): String {
    val now = ZonedDateTime.now(this.zone)
    val duration = Duration.between(this, now)

    val minutes = duration.toMinutes()
    val hours = duration.toHours()
    val days = duration.toDays()

    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "$minutes min ago"
        hours < 24 -> "$hours h ago"
        days < 7 -> "$days days ago"
        else -> this.toUiString()
    }
}
