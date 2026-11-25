package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val keyFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }

    private val shortLabelFormat: SimpleDateFormat
        get() = SimpleDateFormat("MMM d", Locale.US)

    private val fullDisplayFormat: SimpleDateFormat
        get() = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)

    private val monthKeyFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM", Locale.US)

    private val monthDisplayFormat: SimpleDateFormat
        get() = SimpleDateFormat("MMM yy", Locale.US)

    private val dayNameFormat: SimpleDateFormat
        get() = SimpleDateFormat("EEEE", Locale.US)

    fun todayKey(): String = keyFormat.format(Date())

    fun millisToDateKey(millis: Long): String = keyFormat.format(Date(millis))

    fun dateKeyToMillis(dateKey: String): Long? =
        runCatching { keyFormat.parse(dateKey)?.time }.getOrNull()

    fun dayOfWeekFromKey(dateKey: String): String {
        val date = runCatching { keyFormat.parse(dateKey) }.getOrNull() ?: return "Today"
        return dayNameFormat.format(date)
    }

    fun formatShortDate(dateKey: String): String {
        val date = runCatching { keyFormat.parse(dateKey) }.getOrNull() ?: return dateKey
        return shortLabelFormat.format(date)
    }

    fun formatFullDate(dateKey: String): String {
        val date = runCatching { keyFormat.parse(dateKey) }.getOrNull() ?: return dateKey
        return fullDisplayFormat.format(date)
    }

    fun monthKeyFromDateKey(dateKey: String): String {
        val date = runCatching { keyFormat.parse(dateKey) }.getOrNull() ?: return dateKey.take(7)
        return monthKeyFormat.format(date)
    }

    fun formatMonthLabel(monthKey: String): String {
        val date = runCatching { monthKeyFormat.parse(monthKey) }.getOrNull() ?: return monthKey
        return monthDisplayFormat.format(date)
    }

    fun daysOffsetKey(offsetDays: Int, baseKey: String = todayKey()): String {
        val cal = Calendar.getInstance()
        dateKeyToMillis(baseKey)?.let { cal.timeInMillis = it }
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return keyFormat.format(cal.time)
    }

    fun currentWeekDateKeys(referenceKey: String = todayKey()): List<Pair<String, String>> {
        val cal = Calendar.getInstance()
        dateKeyToMillis(referenceKey)?.let { cal.timeInMillis = it }
        cal.firstDayOfWeek = Calendar.MONDAY
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val diffFromMonday = when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> -1
            Calendar.WEDNESDAY -> -2
            Calendar.THURSDAY -> -3
            Calendar.FRIDAY -> -4
            Calendar.SATURDAY -> -5
            Calendar.SUNDAY -> -6
            else -> 0
        }
        cal.add(Calendar.DAY_OF_YEAR, diffFromMonday)
        val shortDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        return shortDays.map { label ->
            val key = keyFormat.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            key to label
        }
    }

    fun weekBucketStartKey(dateKey: String): String {
        val cal = Calendar.getInstance()
        dateKeyToMillis(dateKey)?.let { cal.timeInMillis = it }
        cal.firstDayOfWeek = Calendar.MONDAY
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val diffFromMonday = when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> -1
            Calendar.WEDNESDAY -> -2
            Calendar.THURSDAY -> -3
            Calendar.FRIDAY -> -4
            Calendar.SATURDAY -> -5
            Calendar.SUNDAY -> -6
            else -> 0
        }
        cal.add(Calendar.DAY_OF_YEAR, diffFromMonday)
        return keyFormat.format(cal.time)
    }

    fun daysBetween(olderKey: String, newerKey: String): Int {
        val t1 = dateKeyToMillis(olderKey) ?: return 0
        val t2 = dateKeyToMillis(newerKey) ?: return 0
        return ((t2 - t1) / (1000L * 60L * 60L * 24L)).toInt()
    }
}
