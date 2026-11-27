package com.strength.app.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Formateo de números, pesos, duraciones y fechas para la UI (es-ES). */
object Fmt {

    val locale: Locale = Locale("es", "ES")

    private val symbols = DecimalFormatSymbols(locale)

    private val weightFormat = DecimalFormat("#,##0.##", symbols)
    private val integerFormat = DecimalFormat("#,##0", symbols)
    private val oneDecimalFormat = DecimalFormat("#,##0.0", symbols)

    /** 80 -> "80", 82.5 -> "82,5", 1.25 -> "1,25". */
    fun weight(kg: Double): String = synchronized(weightFormat) { weightFormat.format(kg) }

    /** Texto editable de un peso (sin separador de miles). Vacío si es 0. */
    fun weightInput(kg: Double): String {
        if (kg <= 0.0) return ""
        val plain = if (kg % 1.0 == 0.0) kg.toLong().toString() else kg.toBigDecimal().stripTrailingZeros().toPlainString()
        return plain.replace('.', ',')
    }

    /** Acepta coma o punto como separador decimal. */
    fun parseDecimal(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

    fun integer(value: Double): String = synchronized(integerFormat) { integerFormat.format(value) }

    fun integer(value: Int): String = synchronized(integerFormat) { integerFormat.format(value.toLong()) }

    fun oneDecimal(value: Double): String = synchronized(oneDecimalFormat) { oneDecimalFormat.format(value) }

    /** Volumen total: "850 kg", "12.450 kg". */
    fun volume(kg: Double): String = "${integer(kg)} kg"

    /** Volumen compacto para espacios pequeños: "850 kg", "12,4 t". */
    fun volumeCompact(kg: Double): String =
        if (kg >= 10_000) "${oneDecimal(kg / 1000.0)} t" else "${integer(kg)} kg"

    /** "80 kg × 8" */
    fun set(weightKg: Double, reps: Int): String = "${weight(weightKg)} × $reps"

    /** Cronómetro: "05:23" o "1:05:23". */
    fun clock(totalSeconds: Long): String {
        val s = maxOf(0L, totalSeconds)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, sec)
        else String.format(Locale.US, "%02d:%02d", m, sec)
    }

    /** Duración legible: "45 min", "1 h 05 min". */
    fun duration(totalSeconds: Long): String {
        val minutes = maxOf(0L, totalSeconds) / 60
        return if (minutes >= 60) String.format(Locale.US, "%d h %02d min", minutes / 60, minutes % 60)
        else "$minutes min"
    }

    /** Descanso: "90 s", "2 min", "2:30 min". */
    fun rest(seconds: Int): String = when {
        seconds < 60 -> "$seconds s"
        seconds % 60 == 0 -> "${seconds / 60} min"
        else -> String.format(Locale.US, "%d:%02d min", seconds / 60, seconds % 60)
    }

    /** Rango de repeticiones: "8" o "8–12". */
    fun repRange(min: Int, max: Int): String = if (min == max) "$min" else "$min–$max"

    fun date(epochMillis: Long, pattern: String): String =
        SimpleDateFormat(pattern, locale).format(Date(epochMillis)).replaceFirstChar { it.uppercase() }

    /** "Hoy", "Ayer", "Hace 3 días" o "12 mar". */
    fun relativeDay(epochMillis: Long, now: Long = System.currentTimeMillis()): String {
        val zone = java.time.ZoneId.systemDefault()
        val day = java.time.Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
        val today = java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val diff = java.time.temporal.ChronoUnit.DAYS.between(day, today)
        return when {
            diff <= 0L -> "Hoy"
            diff == 1L -> "Ayer"
            diff < 7L -> "Hace $diff días"
            else -> date(epochMillis, "d MMM")
        }
    }

    /** Pluralización simple: plural(3, "serie", "series") -> "3 series". */
    fun plural(count: Int, singular: String, plural: String): String =
        "$count ${if (count == 1) singular else plural}"
}
