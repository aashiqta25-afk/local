package com.example.model

import androidx.annotation.StringRes
import com.example.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_MINUTES = 1
const val MAX_MINUTES = 1440
const val WATER_STEP_ML = 250

enum class ActivityType(
    @StringRes val labelRes: Int,
) {
    WALKING(R.string.activity_walking),
    CYCLING(R.string.activity_cycling),
    BADMINTON(R.string.activity_badminton),
    GYM(R.string.activity_gym),
    OTHER(R.string.activity_other);

    companion object {
        fun fromNameOrNull(raw: String?): ActivityType? =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

data class ActivityEntry(
    val id: String,
    val dateKey: String,
    val type: ActivityType,
    val minutes: Int,
    val createdAtMillis: Long,
)

data class WaterEntry(
    val id: String,
    val dateKey: String,
    val amountMl: Int = WATER_STEP_ML,
    val createdAtMillis: Long,
)

data class CampusFitData(
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val activities: List<ActivityEntry> = emptyList(),
    val waterEntries: List<WaterEntry> = emptyList(),
)

data class DaySummary(
    val dateKey: String,
    val isToday: Boolean,
    val activities: List<ActivityEntry>,
    val waterEntries: List<WaterEntry>,
) {
    val activeMinutes: Int
        get() = activities.sumOf { it.minutes }

    val waterMl: Int
        get() = waterEntries.sumOf { it.amountMl }

    val waterCount: Int
        get() = waterEntries.size
}

interface TimeProvider {
    fun nowMillis(): Long
    fun todayKey(): String
    fun millisUntilNextMidnight(): Long
}

class SystemTimeProvider : TimeProvider {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun todayKey(): String = DateKeys.fromMillis(nowMillis())

    override fun millisUntilNextMidnight(): Long = DateKeys.millisUntilNextMidnight(nowMillis())
}

object DateKeys {
    private val keyPattern = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun isValid(value: String): Boolean = keyPattern.matches(value)

    fun fromCalendar(calendar: Calendar): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun fromMillis(millis: Long): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = millis
        return fromCalendar(calendar)
    }

    fun toCalendarOrNull(dateKey: String): Calendar? {
        if (!isValid(dateKey)) return null
        val parts = dateKey.split("-")
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (month !in 1..12 || day !in 1..31) return null
        return Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // Trigger strict validation of date (e.g., reject Feb 30).
            runCatching { timeInMillis }.getOrNull() ?: return null
        }
    }

    /** Returns 7 local calendar date keys ending with [endDateKey] (oldest first). */
    fun lastSevenDays(endDateKey: String): List<String> {
        val base = toCalendarOrNull(endDateKey) ?: Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (6 downTo 0).map { daysAgo ->
            val cal = base.clone() as Calendar
            cal.add(Calendar.DAY_OF_MONTH, -daysAgo)
            fromCalendar(cal)
        }
    }

    fun millisUntilNextMidnight(nowMillis: Long): Long {
        val next = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return (next.timeInMillis - nowMillis).coerceAtLeast(1_000L) + 150L
    }

    fun formatFullDate(dateKey: String, locale: Locale = Locale.getDefault()): String {
        val calendar = toCalendarOrNull(dateKey) ?: return dateKey
        return SimpleDateFormat("EEEE, MMM d", locale).format(calendar.time)
    }

    fun formatShortWeekday(dateKey: String, locale: Locale = Locale.getDefault()): String {
        val calendar = toCalendarOrNull(dateKey) ?: return dateKey
        return SimpleDateFormat("EEE", locale).format(calendar.time)
    }

    fun formatDayNumber(dateKey: String, locale: Locale = Locale.getDefault()): String {
        val calendar = toCalendarOrNull(dateKey) ?: return ""
        return SimpleDateFormat("d", locale).format(calendar.time)
    }
}
