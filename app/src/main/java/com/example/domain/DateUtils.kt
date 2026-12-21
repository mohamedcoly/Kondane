package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

/**
 * API 24+ safe calendar-day helpers using epochDay (number of days since 1970-01-01).
 * Using UTC noon for conversions avoids DST off-by-one bugs completely.
 */
object DateUtils {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return yearMonthDayToEpochDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun yearMonthDayToEpochDay(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, monthZeroBased, dayOfMonth, 12, 0, 0)
        }
        return utc.timeInMillis / MILLIS_PER_DAY
    }

    fun epochDayToUtcMillis(epochDay: Long): Long {
        return epochDay * MILLIS_PER_DAY + (MILLIS_PER_DAY / 2)
    }

    fun utcPickerMillisToEpochDay(millis: Long): Long {
        return (millis.toDouble() / MILLIS_PER_DAY.toDouble()).let {
            if (millis >= 0) millis / MILLIS_PER_DAY else (millis - MILLIS_PER_DAY + 1) / MILLIS_PER_DAY
        }
    }

    fun formatShort(epochDay: Long): String {
        val sdf = SimpleDateFormat("dd MMM", Locale.FRENCH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(epochDayToUtcMillis(epochDay))
    }

    fun formatFull(epochDay: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(epochDayToUtcMillis(epochDay))
    }

    fun formatMonthYear(epochDay: Long): String {
        val sdf = SimpleDateFormat("MMM yyyy", Locale.FRENCH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(epochDayToUtcMillis(epochDay))
    }

    fun daysBetween(startEpochDay: Long, endEpochDay: Long): Long = endEpochDay - startEpochDay

    fun formatDurationFr(days: Double): String {
        if (!days.isFinite() || days <= 0.0) return "0 jour"
        val roundedDays = days.roundToLong().coerceAtLeast(1L)
        return when {
            roundedDays < 14L -> "$roundedDays jour${if (roundedDays > 1) "s" else ""}"
            roundedDays < 60L -> {
                val weeks = roundedDays / 7.0
                val formatted = String.format(Locale.FRENCH, "%.1f", weeks).replace(",0", "")
                "$formatted sem. ($roundedDays j)"
            }
            else -> {
                val months = roundedDays / SavingsCalculator.DAYS_PER_MONTH
                val formatted = String.format(Locale.FRENCH, "%.1f", months).replace(",0", "")
                "$formatted mois ($roundedDays j)"
            }
        }
    }
}
