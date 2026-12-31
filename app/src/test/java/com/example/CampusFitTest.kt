package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.CampusFitJson
import com.example.data.CampusFitRepository
import com.example.model.ActivityType
import com.example.model.DEFAULT_DAILY_GOAL_MINUTES
import com.example.model.TimeProvider
import com.example.ui.CampusFitApp
import com.example.ui.theme.CampusFitTheme
import com.example.viewmodel.CampusFitViewModel
import com.example.viewmodel.MinutesValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeTimeProvider(
    var currentDateKey: String = "2026-12-31",
    var clockMillis: Long = 1_798_705_000_000L,
) : TimeProvider {
    override fun nowMillis(): Long {
        clockMillis += 1_000L
        return clockMillis
    }

    override fun todayKey(): String = currentDateKey

    override fun millisUntilNextMidnight(): Long = 60_000L
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CampusFitTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var repository: CampusFitRepository
    private lateinit var timeProvider: FakeTimeProvider

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val prefs = context.getSharedPreferences(CampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        repository = CampusFitRepository(prefs)
        timeProvider = FakeTimeProvider(currentDateKey = "2026-12-31")
    }

    @Test
    fun `activity totals, delete walk, and water undo scenario`() {
        val vm = CampusFitViewModel(repository, timeProvider, autoScheduleMidnight = false)

        // Starts empty with default goal 30.
        assertEquals(0, vm.uiState.value.todayActiveMinutes)
        assertEquals(0, vm.uiState.value.todayWaterMl)
        assertEquals(DEFAULT_DAILY_GOAL_MINUTES, vm.uiState.value.dailyGoalMinutes)

        // 12 min walking + 18 min badminton = 30 min.
        assertTrue(vm.addActivity(ActivityType.WALKING, "12") is MinutesValidation.Valid)
        assertTrue(vm.addActivity(ActivityType.BADMINTON, "18") is MinutesValidation.Valid)
        assertEquals(30, vm.uiState.value.todayActiveMinutes)
        assertTrue(vm.uiState.value.isGoalReached)
        assertEquals(1.0f, vm.uiState.value.ringProgress, 0.001f)

        // Deleting the walk leaves 18 min.
        val walkEntry = vm.uiState.value.todayActivities.first { it.type == ActivityType.WALKING }
        vm.deleteActivity(walkEntry.id)
        assertEquals(18, vm.uiState.value.todayActiveMinutes)
        assertFalse(vm.uiState.value.isGoalReached)
        assertEquals(0.6f, vm.uiState.value.ringProgress, 0.001f)

        // Two water taps then Undo leaves 250 mL.
        vm.addWater()
        vm.addWater()
        assertEquals(500, vm.uiState.value.todayWaterMl)
        assertTrue(vm.undoLastWaterToday())
        assertEquals(250, vm.uiState.value.todayWaterMl)
    }

    @Test
    fun `above goal keeps actual total and caps ring at 100 percent`() {
        val vm = CampusFitViewModel(repository, timeProvider, autoScheduleMidnight = false)
        vm.addActivity(ActivityType.GYM, "45")
        assertEquals(45, vm.uiState.value.todayActiveMinutes)
        assertEquals(1.0f, vm.uiState.value.ringProgress, 0.001f)
        assertTrue(vm.uiState.value.isGoalReached)
    }

    @Test
    fun `validation rejects invalid minutes and goal values`() {
        listOf("", "   ", "0", "-5", "12.5", "abc", "1441", "99999").forEach { bad ->
            assertTrue(
                "Expected invalid for '$bad'",
                CampusFitViewModel.validateWholeMinutes(bad) is MinutesValidation.Invalid,
            )
        }
        listOf("1", "30", "1440").forEach { good ->
            assertTrue(
                "Expected valid for '$good'",
                CampusFitViewModel.validateWholeMinutes(good) is MinutesValidation.Valid,
            )
        }
    }

    @Test
    fun `persists across relaunch and handles date rollover and clear all`() {
        val firstVm = CampusFitViewModel(repository, timeProvider, autoScheduleMidnight = false)
        firstVm.updateDailyGoal("40")
        firstVm.addActivity(ActivityType.CYCLING, "25")
        firstVm.addWater()

        // Simulate relaunch with a fresh ViewModel reading the same SharedPreferences.
        val relaunchedVm = CampusFitViewModel(repository, timeProvider, autoScheduleMidnight = false)
        assertEquals(40, relaunchedVm.uiState.value.dailyGoalMinutes)
        assertEquals(25, relaunchedVm.uiState.value.todayActiveMinutes)
        assertEquals(250, relaunchedVm.uiState.value.todayWaterMl)

        // Simulate midnight rollover to next day.
        timeProvider.currentDateKey = "2027-01-01"
        relaunchedVm.refreshDate()
        assertEquals("2027-01-01", relaunchedVm.uiState.value.todayKey)
        assertEquals(0, relaunchedVm.uiState.value.todayActiveMinutes)
        assertEquals(0, relaunchedVm.uiState.value.todayWaterMl)
        assertEquals(25, relaunchedVm.uiState.value.weeklyActiveMinutes)
        assertEquals(250, relaunchedVm.uiState.value.weeklyWaterMl)
        assertEquals(7, relaunchedVm.uiState.value.weekDays.size)

        // Selecting yesterday reveals its entries and water total.
        relaunchedVm.selectWeekDate("2026-12-31")
        assertEquals(25, relaunchedVm.uiState.value.selectedWeekDay?.activeMinutes)
        assertEquals(250, relaunchedVm.uiState.value.selectedWeekDay?.waterMl)

        // Clear all wipes everything and resets goal to default 30.
        relaunchedVm.clearAllData()
        assertEquals(30, relaunchedVm.uiState.value.dailyGoalMinutes)
        assertEquals(0, relaunchedVm.uiState.value.weeklyActiveMinutes)
        assertEquals(0, relaunchedVm.uiState.value.weeklyWaterMl)
    }

    @Test
    fun `corrupted json safely resets to empty default data`() {
        val decoded = CampusFitJson.decode("{not-valid-json")
        assertEquals(DEFAULT_DAILY_GOAL_MINUTES, decoded.dailyGoalMinutes)
        assertTrue(decoded.activities.isEmpty())
        assertTrue(decoded.waterEntries.isEmpty())
    }

    @Test
    fun `ui flow logs activities deletes walk undoes water and shows week tab`() {
        val vm = CampusFitViewModel(repository, timeProvider, autoScheduleMidnight = false)

        composeRule.setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = vm)
            }
        }
        composeRule.waitForIdle()

        // Initially Undo water is disabled.
        composeRule.onNodeWithTag("today_list").performScrollToKey("water_card")
        composeRule.onNodeWithTag("undo_water_button").assertIsNotEnabled()

        // Log 12 min walking.
        composeRule.onNodeWithTag("today_list").performScrollToKey("log_activity_cta")
        composeRule.onNodeWithTag("log_activity_button").performClick()
        composeRule.onNodeWithTag("activity_type_walking").performClick()
        composeRule.onNodeWithTag("activity_minutes_input").performTextInput("12")
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("today_list").performScrollToKey("hero_ring_card")
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("12")

        // Log 18 min badminton -> reaches 30.
        composeRule.onNodeWithTag("today_list").performScrollToKey("log_activity_cta")
        composeRule.onNodeWithTag("log_activity_button").performClick()
        composeRule.onNodeWithTag("activity_type_badminton").performClick()
        composeRule.onNodeWithTag("activity_minutes_input").performTextInput("18")
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("today_list").performScrollToKey("hero_ring_card")
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("30")
        composeRule.onNodeWithText("Goal reached").assertIsDisplayed()

        // Reject invalid decimal inline before closing.
        composeRule.onNodeWithTag("today_list").performScrollToKey("log_activity_cta")
        composeRule.onNodeWithTag("log_activity_button").performClick()
        composeRule.onNodeWithTag("activity_minutes_input").performTextInput("12.5")
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("activity_minutes_error", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("activity_minutes_input").performTextClearance()
        composeRule.onNodeWithTag("close_log_sheet_button").performClick()
        composeRule.waitForIdle()

        // Delete Walking -> leaves 18 min.
        val walkId = vm.uiState.value.todayActivities.first { it.type == ActivityType.WALKING }.id
        composeRule.onNodeWithTag("today_list").performScrollToKey("entries_card")
        composeRule.onNodeWithTag("delete_entry_$walkId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_list").performScrollToKey("hero_ring_card")
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("18")

        // Two water taps then Undo -> leaves 250 mL.
        composeRule.onNodeWithTag("today_list").performScrollToKey("water_card")
        composeRule.onNodeWithTag("add_water_button").performClick()
        composeRule.onNodeWithTag("add_water_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_water_value").assertTextEquals("500 mL")

        composeRule.onNodeWithTag("undo_water_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_water_value").assertTextEquals("250 mL")

        // Switch to Week tab and verify totals.
        composeRule.onNodeWithTag("tab_week").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("week_list").performScrollToKey("weekly_total_card")
        composeRule.onNodeWithTag("weekly_active_minutes_total").assertTextEquals("18")
        composeRule.onNodeWithTag("week_list").performScrollToKey("selected_day_detail")
        composeRule.onNodeWithTag("selected_day_water").assertTextEquals("250 mL")
    }
}
