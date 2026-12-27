package com.gymlog.app.util

import java.text.DecimalFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val kgFormatter = DecimalFormat("0.##")
private val dateShortFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
private val dateFullFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())
private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

fun formatKg(value: Double): String {
    val clean = if (value % 1.0 == 0.0) value.toInt().toString() else kgFormatter.format(value)
    return "$clean kg"
}

fun formatKgNumber(value: Double): String {
    return if (value == 0.0) "" else if (value % 1.0 == 0.0) value.toInt().toString() else kgFormatter.format(value)
}

fun formatVolumeKg(volume: Double): String {
    return when {
        volume >= 10000 -> String.format(Locale.getDefault(), "%.1ft", volume / 1000.0)
        volume % 1.0 == 0.0 -> "${volume.toInt()} kg"
        else -> "${kgFormatter.format(volume)} kg"
    }
}

fun formatDuration(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, sec)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", m, sec)
    }
}

fun formatRestShort(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0 && s == 0) "${m}m"
    else if (m > 0) "${m}m ${s}s"
    else "${s}s"
}

fun epochMillisToLocalDate(millis: Long): LocalDate {
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
}

fun localDateToStartEpochMillis(date: LocalDate): Long {
    return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun formatShortDate(millis: Long): String = epochMillisToLocalDate(millis).format(dateShortFormatter)

fun formatFullDate(millis: Long): String = epochMillisToLocalDate(millis).format(dateFullFormatter)

fun formatFullDate(date: LocalDate): String = date.format(dateFullFormatter)

fun formatMonthYear(date: LocalDate): String = date.format(monthYearFormatter)

fun formatTime(millis: Long): String {
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFormatter)
}

/** Epley formula for estimated 1-rep max (in kg). */
fun estimate1RM(weightKg: Double, reps: Int): Double {
    if (weightKg <= 0.0 || reps <= 0) return 0.0
    if (reps == 1) return weightKg
    return (weightKg * (1.0 + reps / 30.0) * 10.0).roundToInt() / 10.0
}

fun dayOfWeekShortLabel(dayOfWeek: Int?): String? = when (dayOfWeek) {
    1 -> "Mon"
    2 -> "Tue"
    3 -> "Wed"
    4 -> "Thu"
    5 -> "Fri"
    6 -> "Sat"
    7 -> "Sun"
    else -> null
}
