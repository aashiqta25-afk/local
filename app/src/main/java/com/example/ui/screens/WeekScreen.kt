package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DateKeys
import com.example.ui.components.ActivityEntryRow
import com.example.ui.components.CampusFitCard
import com.example.ui.components.WeekBarChart
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.MutedGreen
import com.example.ui.theme.SoftSageSurface
import com.example.ui.theme.TrackSage
import com.example.ui.theme.WaterGreen
import com.example.ui.theme.WaterSoftSurface
import com.example.viewmodel.CampusFitUiState

@Composable
fun WeekScreen(
    uiState: CampusFitUiState,
    onSelectDate: (String) -> Unit,
    onDeleteActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedDay = uiState.selectedWeekDay
    val isEmptyWeek = uiState.weeklyActiveMinutes == 0 && uiState.weeklyWaterMl == 0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("week_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "week_subtitle") {
                Text(
                    text = stringResource(R.string.last_seven_days),
                    style = MaterialTheme.typography.titleMedium,
                    color = MutedGreen,
                )
            }

            item(key = "weekly_total_card") {
                CampusFitCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.weekly_total),
                            style = MaterialTheme.typography.titleSmall,
                            color = MutedGreen,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = uiState.weeklyActiveMinutes.toString(),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = DeepGreen,
                                    modifier = Modifier.testTag("weekly_active_minutes_total"),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "min",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MutedGreen,
                                    modifier = Modifier.padding(bottom = 10.dp),
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SoftSageSurface,
                                ) {
                                    Text(
                                        text = "${uiState.activeDaysCount} / 7 days active",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepGreen,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${uiState.weeklyWaterMl} mL water",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WaterGreen,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "week_chart_card") {
                CampusFitCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 18.dp),
                    ) {
                        WeekBarChart(
                            days = uiState.weekDays,
                            selectedDateKey = uiState.selectedWeekDateKey,
                            dailyGoalMinutes = uiState.dailyGoalMinutes,
                            onSelectDate = onSelectDate,
                        )
                    }
                }
            }

            if (isEmptyWeek) {
                item(key = "empty_week_banner") {
                    CampusFitCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(SoftSageSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MutedGreen,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.empty_week_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepGreen,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.empty_week_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedGreen,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            if (selectedDay != null) {
                item(key = "selected_day_detail") {
                    CampusFitCard(
                        modifier = Modifier.testTag("selected_day_detail_card"),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = DateKeys.formatFullDate(selectedDay.dateKey),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = DeepGreen,
                                        )
                                        if (selectedDay.isToday) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = LimeSoft,
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.tab_today),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DeepGreen,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = SoftSageSurface,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = "Active",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedGreen,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${selectedDay.activeMinutes} min",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = DeepGreen,
                                                modifier = Modifier.testTag("selected_day_minutes"),
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = WaterSoftSurface,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.WaterDrop,
                                                    contentDescription = null,
                                                    tint = WaterGreen,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Text(
                                                    text = "Water",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WaterGreen,
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${selectedDay.waterMl} mL",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = DeepGreen,
                                                modifier = Modifier.testTag("selected_day_water"),
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = TrackSage, thickness = 1.dp)

                            if (selectedDay.activities.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.no_entries_selected_day),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedGreen,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                                )
                            } else {
                                selectedDay.activities.forEachIndexed { index, entry ->
                                    ActivityEntryRow(
                                        entry = entry,
                                        onDelete = { onDeleteActivity(entry.id) },
                                    )
                                    if (index < selectedDay.activities.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = TrackSage,
                                            thickness = 1.dp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "week_bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
