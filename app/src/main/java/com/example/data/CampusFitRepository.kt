package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.CampusFitData
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.DateKeys
import com.example.model.MAX_MINUTES
import com.example.model.MIN_MINUTES
import com.example.model.WaterEntry
import org.json.JSONArray
import org.json.JSONObject

interface CampusFitStorage {
    fun load(): CampusFitData
    fun save(data: CampusFitData)
    fun clear()
}

class CampusFitRepository(
    private val prefs: SharedPreferences,
) : CampusFitStorage {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    )

    override fun load(): CampusFitData {
        val raw = prefs.getString(KEY_STATE_JSON, null) ?: return CampusFitData()
        return CampusFitJson.decode(raw)
    }

    override fun save(data: CampusFitData) {
        val encoded = CampusFitJson.encode(data)
        prefs.edit().putString(KEY_STATE_JSON, encoded).apply()
    }

    override fun clear() {
        prefs.edit().remove(KEY_STATE_JSON).apply()
    }

    companion object {
        const val PREFS_NAME = "campus_fit_prefs"
        const val KEY_STATE_JSON = "campus_fit_state_v1"
    }
}

object CampusFitJson {
    private const val FIELD_GOAL = "dailyGoalMinutes"
    private const val FIELD_ACTIVITIES = "activities"
    private const val FIELD_WATER = "waterEntries"

    private const val FIELD_ID = "id"
    private const val FIELD_DATE_KEY = "dateKey"
    private const val FIELD_TYPE = "type"
    private const val FIELD_MINUTES = "minutes"
    private const val FIELD_AMOUNT_ML = "amountMl"
    private const val FIELD_CREATED_AT = "createdAtMillis"

    fun encode(data: CampusFitData): String {
        val root = JSONObject()
        val safeGoal = data.dailyGoalMinutes.coerceIn(MIN_MINUTES, MAX_MINUTES)
        root.put(FIELD_GOAL, safeGoal)

        val activitiesArray = JSONArray()
        for (entry in data.activities) {
            activitiesArray.put(
                JSONObject().apply {
                    put(FIELD_ID, entry.id)
                    put(FIELD_DATE_KEY, entry.dateKey)
                    put(FIELD_TYPE, entry.type.name)
                    put(FIELD_MINUTES, entry.minutes)
                    put(FIELD_CREATED_AT, entry.createdAtMillis)
                },
            )
        }
        root.put(FIELD_ACTIVITIES, activitiesArray)

        val waterArray = JSONArray()
        for (entry in data.waterEntries) {
            waterArray.put(
                JSONObject().apply {
                    put(FIELD_ID, entry.id)
                    put(FIELD_DATE_KEY, entry.dateKey)
                    put(FIELD_AMOUNT_ML, entry.amountMl)
                    put(FIELD_CREATED_AT, entry.createdAtMillis)
                },
            )
        }
        root.put(FIELD_WATER, waterArray)

        return root.toString()
    }

    fun decode(rawJson: String): CampusFitData = runCatching {
        val root = JSONObject(rawJson)
        val rawGoal = root.optInt(FIELD_GOAL, DEFAULT_DAILY_GOAL_MINUTES)
        val goal = if (rawGoal in MIN_MINUTES..MAX_MINUTES) rawGoal else DEFAULT_DAILY_GOAL_MINUTES

        val activities = mutableListOf<ActivityEntry>()
        val activitiesArray = root.optJSONArray(FIELD_ACTIVITIES) ?: JSONArray()
        for (i in 0 until activitiesArray.length()) {
            val obj = activitiesArray.optJSONObject(i) ?: continue
            val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
            val dateKey = obj.optString(FIELD_DATE_KEY)
            if (DateKeys.toCalendarOrNull(dateKey) == null) continue
            val type = ActivityType.fromNameOrNull(obj.optString(FIELD_TYPE)) ?: continue
            val minutes = obj.optInt(FIELD_MINUTES, -1)
            if (minutes !in MIN_MINUTES..MAX_MINUTES) continue
            val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
            activities.add(
                ActivityEntry(
                    id = id,
                    dateKey = dateKey,
                    type = type,
                    minutes = minutes,
                    createdAtMillis = createdAt,
                ),
            )
        }

        val waterEntries = mutableListOf<WaterEntry>()
        val waterArray = root.optJSONArray(FIELD_WATER) ?: JSONArray()
        for (i in 0 until waterArray.length()) {
            val obj = waterArray.optJSONObject(i) ?: continue
            val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
            val dateKey = obj.optString(FIELD_DATE_KEY)
            if (DateKeys.toCalendarOrNull(dateKey) == null) continue
            val amountMl = obj.optInt(FIELD_AMOUNT_ML, -1)
            if (amountMl <= 0) continue
            val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
            waterEntries.add(
                WaterEntry(
                    id = id,
                    dateKey = dateKey,
                    amountMl = amountMl,
                    createdAtMillis = createdAt,
                ),
            )
        }

        CampusFitData(
            dailyGoalMinutes = goal,
            activities = activities,
            waterEntries = waterEntries,
        )
    }.getOrDefault(CampusFitData())
}
