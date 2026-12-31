package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CampusFitStorage
import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.CampusFitData
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.DateKeys
import com.example.model.DaySummary
import com.example.model.MAX_MINUTES
import com.example.model.MIN_MINUTES
import com.example.model.SystemTimeProvider
import com.example.model.TimeProvider
import com.example.model.WATER_STEP_ML
import com.example.model.WaterEntry
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class CampusFitUiState(
    val todayKey: String,
    val selectedWeekDateKey: String,
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val todayActivities: List<ActivityEntry> = emptyList(),
    val todayActiveMinutes: Int = 0,
    val todayWaterMl: Int = 0,
    val todayWaterCount: Int = 0,
    val weekDays: List<DaySummary> = emptyList(),
    val weeklyActiveMinutes: Int = 0,
    val weeklyWaterMl: Int = 0,
    val lastDeletedActivity: ActivityEntry? = null,
) {
    val ringProgress: Float
        get() = if (dailyGoalMinutes <= 0) {
            0f
        } else {
            (todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
        }

    val isGoalReached: Boolean
        get() = todayActiveMinutes >= dailyGoalMinutes && dailyGoalMinutes > 0

    val remainingMinutes: Int
        get() = (dailyGoalMinutes - todayActiveMinutes).coerceAtLeast(0)

    val activeDaysCount: Int
        get() = weekDays.count { it.activeMinutes > 0 }

    val selectedWeekDay: DaySummary?
        get() = weekDays.firstOrNull { it.dateKey == selectedWeekDateKey } ?: weekDays.lastOrNull()

    val canUndoWaterToday: Boolean
        get() = todayWaterCount > 0
}

sealed interface MinutesValidation {
    data class Valid(val minutes: Int) : MinutesValidation
    data class Invalid(val message: String) : MinutesValidation
}

class CampusFitViewModel(
    private val storage: CampusFitStorage,
    private val timeProvider: TimeProvider = SystemTimeProvider(),
    private val autoScheduleMidnight: Boolean = true,
) : ViewModel() {

    private var currentData: CampusFitData = storage.load()
    private var todayKey: String = timeProvider.todayKey()
    private var selectedWeekDateKey: String = todayKey
    private var lastDeletedActivity: ActivityEntry? = null

    private val _uiState = MutableStateFlow(buildUiState())
    val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

    init {
        if (autoScheduleMidnight) {
            scheduleMidnightRefresh()
        }
    }

    private fun scheduleMidnightRefresh() {
        viewModelScope.launch {
            while (isActive) {
                val waitMillis = timeProvider.millisUntilNextMidnight()
                delay(waitMillis)
                refreshDate()
            }
        }
    }

    fun refreshDate() {
        val latestToday = timeProvider.todayKey()
        if (latestToday != todayKey) {
            val previousToday = todayKey
            todayKey = latestToday
            val validWeekKeys = DateKeys.lastSevenDays(todayKey)
            if (selectedWeekDateKey == previousToday || selectedWeekDateKey !in validWeekKeys) {
                selectedWeekDateKey = todayKey
            }
            emitState()
        }
    }

    fun addActivity(type: ActivityType, rawMinutes: String): MinutesValidation {
        val validation = validateWholeMinutes(rawMinutes)
        if (validation is MinutesValidation.Valid) {
            // Re-check date in case midnight crossed while the sheet was open.
            val activeDate = timeProvider.todayKey()
            if (activeDate != todayKey) {
                todayKey = activeDate
                selectedWeekDateKey = activeDate
            }
            val newEntry = ActivityEntry(
                id = UUID.randomUUID().toString(),
                dateKey = todayKey,
                type = type,
                minutes = validation.minutes,
                createdAtMillis = timeProvider.nowMillis(),
            )
            currentData = currentData.copy(
                activities = currentData.activities + newEntry,
            )
            storage.save(currentData)
            emitState()
        }
        return validation
    }

    fun deleteActivity(entryId: String): ActivityEntry? {
        val target = currentData.activities.firstOrNull { it.id == entryId } ?: return null
        lastDeletedActivity = target
        currentData = currentData.copy(
            activities = currentData.activities.filterNot { it.id == entryId },
        )
        storage.save(currentData)
        emitState()
        return target
    }

    fun undoLastDeletedActivity() {
        val toRestore = lastDeletedActivity ?: return
        lastDeletedActivity = null
        if (currentData.activities.none { it.id == toRestore.id }) {
            currentData = currentData.copy(
                activities = currentData.activities + toRestore,
            )
            storage.save(currentData)
        }
        emitState()
    }

    fun clearLastDeletedActivity() {
        if (lastDeletedActivity != null) {
            lastDeletedActivity = null
            emitState()
        }
    }

    fun addWater() {
        val activeDate = timeProvider.todayKey()
        if (activeDate != todayKey) {
            todayKey = activeDate
            selectedWeekDateKey = activeDate
        }
        val entry = WaterEntry(
            id = UUID.randomUUID().toString(),
            dateKey = todayKey,
            amountMl = WATER_STEP_ML,
            createdAtMillis = timeProvider.nowMillis(),
        )
        currentData = currentData.copy(
            waterEntries = currentData.waterEntries + entry,
        )
        storage.save(currentData)
        emitState()
    }

    fun undoLastWaterToday(): Boolean {
        val today = timeProvider.todayKey()
        if (today != todayKey) {
            todayKey = today
            selectedWeekDateKey = today
            emitState()
            return false
        }
        val indexToRemove = currentData.waterEntries.indexOfLast { it.dateKey == todayKey }
        if (indexToRemove == -1) return false
        val updated = currentData.waterEntries.toMutableList().apply { removeAt(indexToRemove) }
        currentData = currentData.copy(waterEntries = updated)
        storage.save(currentData)
        emitState()
        return true
    }

    fun updateDailyGoal(rawMinutes: String): MinutesValidation {
        val validation = validateWholeMinutes(rawMinutes)
        if (validation is MinutesValidation.Valid) {
            currentData = currentData.copy(dailyGoalMinutes = validation.minutes)
            storage.save(currentData)
            emitState()
        }
        return validation
    }

    fun selectWeekDate(dateKey: String) {
        val weekKeys = DateKeys.lastSevenDays(todayKey)
        if (dateKey in weekKeys) {
            selectedWeekDateKey = dateKey
            emitState()
        }
    }

    fun clearAllData() {
        storage.clear()
        currentData = CampusFitData(dailyGoalMinutes = DEFAULT_DAILY_GOAL_MINUTES)
        lastDeletedActivity = null
        todayKey = timeProvider.todayKey()
        selectedWeekDateKey = todayKey
        emitState()
    }

    private fun emitState() {
        _uiState.value = buildUiState()
    }

    private fun buildUiState(): CampusFitUiState {
        val activitiesByDate = currentData.activities.groupBy { it.dateKey }
        val waterByDate = currentData.waterEntries.groupBy { it.dateKey }

        val todayActivities = activitiesByDate[todayKey]
            .orEmpty()
            .sortedByDescending { it.createdAtMillis }
        val todayWater = waterByDate[todayKey].orEmpty()

        val weekKeys = DateKeys.lastSevenDays(todayKey)
        val weekDays = weekKeys.map { key ->
            DaySummary(
                dateKey = key,
                isToday = key == todayKey,
                activities = activitiesByDate[key].orEmpty().sortedByDescending { it.createdAtMillis },
                waterEntries = waterByDate[key].orEmpty(),
            )
        }

        val resolvedSelected = if (selectedWeekDateKey in weekKeys) selectedWeekDateKey else todayKey

        return CampusFitUiState(
            todayKey = todayKey,
            selectedWeekDateKey = resolvedSelected,
            dailyGoalMinutes = currentData.dailyGoalMinutes,
            todayActivities = todayActivities,
            todayActiveMinutes = todayActivities.sumOf { it.minutes },
            todayWaterMl = todayWater.sumOf { it.amountMl },
            todayWaterCount = todayWater.size,
            weekDays = weekDays,
            weeklyActiveMinutes = weekDays.sumOf { it.activeMinutes },
            weeklyWaterMl = weekDays.sumOf { it.waterMl },
            lastDeletedActivity = lastDeletedActivity,
        )
    }

    companion object {
        fun validateWholeMinutes(raw: String): MinutesValidation {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) {
                return MinutesValidation.Invalid("Enter a number of minutes from $MIN_MINUTES to $MAX_MINUTES.")
            }
            if (!trimmed.all { it.isDigit() }) {
                return MinutesValidation.Invalid("Use whole digits only (no decimals or symbols).")
            }
            val parsed = trimmed.toIntOrNull()
                ?: return MinutesValidation.Invalid("Enter a whole number from $MIN_MINUTES to $MAX_MINUTES.")
            if (parsed < MIN_MINUTES || parsed > MAX_MINUTES) {
                return MinutesValidation.Invalid("Enter a value between $MIN_MINUTES and $MAX_MINUTES minutes.")
            }
            return MinutesValidation.Valid(parsed)
        }

        fun factory(
            storage: CampusFitStorage,
            timeProvider: TimeProvider = SystemTimeProvider(),
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(CampusFitViewModel::class.java)) {
                    return CampusFitViewModel(storage, timeProvider) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
