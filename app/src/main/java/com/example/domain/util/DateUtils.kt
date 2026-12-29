package com.example.domain.util

import java.util.Calendar
import java.util.Locale

/**
 * Pure Kotlin immutable calendar date (compatible with minSdk 24 without java.time desugaring).
 */
data class SimpleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<SimpleDate> {

    init {
        require(month in 1..12) { "Bulan harus di antara 1 dan 12" }
        require(day in 1..daysInMonth(year, month)) { "Tanggal tidak valid untuk $month/$year" }
    }

    override fun compareTo(other: SimpleDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toIsoString(): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun toEpochDay(): Long {
        // Howard Hinnant's civil-to-days algorithm (exact proleptic Gregorian calendar)
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val m = month.toLong()
        val d = day.toLong()
        val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun plusDays(days: Int): SimpleDate {
        return fromEpochDay(toEpochDay() + days.toLong())
    }

    fun daysUntil(other: SimpleDate): Int {
        return (other.toEpochDay() - this.toEpochDay()).toInt()
    }

    fun toUtcMillis(): Long {
        return toEpochDay() * MILLIS_PER_DAY
    }

    fun dayOfWeekMondayBased(): Int {
        // 1 = Senin .. 7 = Minggu; 1970-01-01 was Thursday (4)
        val raw = ((toEpochDay() + 3L) % 7L + 7L) % 7L
        return raw.toInt() + 1
    }

    fun formatFullIndonesian(): String {
        return "$day ${monthName(month)} $year"
    }

    fun formatShortIndonesian(): String {
        return "$day ${shortMonthName(month)} $year"
    }

    fun formatDayMonth(): String {
        return "$day ${shortMonthName(month)}"
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L

        val INDONESIAN_MONTHS = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )

        val INDONESIAN_SHORT_MONTHS = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )

        val WEEKDAY_SHORT = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

        fun monthName(month: Int): String = INDONESIAN_MONTHS[(month - 1).coerceIn(0, 11)]

        fun shortMonthName(month: Int): String = INDONESIAN_SHORT_MONTHS[(month - 1).coerceIn(0, 11)]

        fun isLeapYear(year: Int): Boolean {
            return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        }

        fun daysInMonth(year: Int, month: Int): Int {
            return when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if (isLeapYear(year)) 29 else 28
                else -> 30
            }
        }

        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun parseIso(value: String?): SimpleDate? {
            if (value.isNullOrBlank()) return null
            val clean = value.trim().take(10)
            val parts = clean.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12) return null
            if (d !in 1..daysInMonth(y, m)) return null
            return SimpleDate(y, m, d)
        }

        fun fromEpochDay(epochDay: Long): SimpleDate {
            // Howard Hinnant's days-to-civil algorithm
            val z = epochDay + 719468
            val era = (if (z >= 0) z else z - 146096) / 146097
            val doe = z - era * 146097
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val y = yoe + era * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = mp + if (mp < 10) 3 else -9
            val year = y + if (m <= 2) 1 else 0
            return SimpleDate(year.toInt(), m.toInt(), d.toInt())
        }

        fun fromUtcMillis(millis: Long): SimpleDate {
            val epochDay = Math.floorDiv(millis, MILLIS_PER_DAY)
            return fromEpochDay(epochDay)
        }

        fun formatRangeIndonesian(start: SimpleDate, end: SimpleDate?): String {
            if (end == null) {
                return "${start.day} ${monthName(start.month)} ${start.year} – Sedang berlangsung"
            }
            return when {
                start == end -> start.formatFullIndonesian()
                start.year == end.year && start.month == end.month ->
                    "${start.day}–${end.day} ${monthName(start.month)} ${start.year}"
                start.year == end.year ->
                    "${start.day} ${shortMonthName(start.month)} – ${end.day} ${shortMonthName(end.month)} ${start.year}"
                else ->
                    "${start.formatShortIndonesian()} – ${end.formatShortIndonesian()}"
            }
        }

        fun coerceDay(year: Int, month: Int, desiredDay: Int): SimpleDate {
            val max = daysInMonth(year, month)
            return SimpleDate(year, month, desiredDay.coerceIn(1, max))
        }
    }
}
