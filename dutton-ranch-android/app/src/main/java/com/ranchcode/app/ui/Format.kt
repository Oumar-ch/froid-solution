package com.ranchcode.app.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LONG_DATE = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)
private val SHORT_DATE = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH)

fun LocalDate.longFr(): String = format(LONG_DATE).replaceFirstChar { it.uppercase() }

fun LocalDate.shortFr(): String = format(SHORT_DATE).replaceFirstChar { it.uppercase() }

fun formatTime(hour: Int, minute: Int): String =
    String.format(Locale.FRANCE, "%02d:%02d", hour, minute)

/** "Lun Mar Jeu" a partir du masque de jours d'une habitude. */
fun daysMaskLabel(mask: Int): String {
    val names = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
    if (mask == 0b1111111) return "Tous les jours"
    if (mask == 0b0011111) return "En semaine"
    if (mask == 0b1100000) return "Week-end"
    val selected = names.filterIndexed { index, _ -> mask shr index and 1 == 1 }
    return if (selected.isEmpty()) "Jamais" else selected.joinToString(" ")
}
