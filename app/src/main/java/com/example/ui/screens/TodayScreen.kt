package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DateKeys
import com.example.model.WATER_STEP_ML
import com.example.ui.components.ActivityEntryRow
import com.example.ui.components.ActivityProgressRing
import com.example.ui.components.CampusFitCard
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.MutedGreen
import com.example.ui.theme.OffWhiteBackground
import com.example.ui.theme.SoftSageSurface
import com.example.ui.theme.TrackSage
import com.example.ui.theme.WaterGreen
import com.example.ui.theme.WaterSoftSurface
import com.example.viewmodel.CampusFitUiState

@Composable
fun TodayScreen(
    uiState: CampusFitUiState,
    onOpenLogSheet: () -> Unit,
    onOpenEditGoal: () -> Unit,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onDeleteActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formattedToday = DateKeys.formatFullDate(uiState.todayKey)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("today_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "today_date") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = formattedToday,
                        style = MaterialTheme.typography.titleMedium,
                        color = MutedGreen,
                        modifier = Modifier.testTag("today_date_label"),
                    )
                }
            }

            item(key = "hero_ring_card") {
                CampusFitCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ActivityProgressRing(
                            activeMinutes = uiState.todayActiveMinutes,
                            goalMinutes = uiState.dailyGoalMinutes,
                            progress = uiState.ringProgress,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (uiState.isGoalReached) LimeSoft else SoftSageSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (uiState.isGoalReached) LimeAccent else HairlineBorder,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (uiState.isGoalReached) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = DeepGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (uiState.todayActiveMinutes > uiState.dailyGoalMinutes) {
                                            "Goal reached · +${uiState.todayActiveMinutes - uiState.dailyGoalMinutes} min"
                                        } else {
                                            stringResource(R.string.goal_reached)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepGreen,
                                    )
                                } else {
                                    Text(
                                        text = "${uiState.remainingMinutes} min to go",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepGreen,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        TextButton(
                            onClick = onOpenEditGoal,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("edit_goal_button"),
                        ) {
                            Text(
                                text = "Goal: ${uiState.dailyGoalMinutes} min",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepGreen,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit daily goal",
                                tint = MutedGreen,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            item(key = "log_activity_cta") {
                Button(
                    onClick = onOpenLogSheet,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeAccent,
                        contentColor = DeepGreen,
                    ),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("log_activity_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.log_activity),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            item(key = "water_card") {
                CampusFitCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(WaterSoftSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = WaterGreen,
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.water_today),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MutedGreen,
                                )
                                Text(
                                    text = "${uiState.todayWaterMl} mL",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = DeepGreen,
                                    modifier = Modifier.testTag("today_water_value"),
                                )
                            }

                            Text(
                                text = "${uiState.todayWaterCount} × $WATER_STEP_ML",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGreen,
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onAddWater,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepGreen,
                                    contentColor = OffWhiteBackground,
                                ),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("add_water_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.add_water),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            OutlinedButton(
                                onClick = onUndoWater,
                                enabled = uiState.canUndoWaterToday,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (uiState.canUndoWaterToday) DeepGreen else TrackSage,
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = DeepGreen,
                                    disabledContentColor = MutedGreen.copy(alpha = 0.45f),
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("undo_water_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.undo),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "entries_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.today_activity_heading),
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepGreen,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftSageSurface,
                    ) {
                        Text(
                            text = "${uiState.todayActivities.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (uiState.todayActivities.isEmpty()) {
                item(key = "empty_today") {
                    CampusFitCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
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
                                    imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                                    contentDescription = null,
                                    tint = MutedGreen,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.empty_today_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepGreen,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.empty_today_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedGreen,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                item(key = "entries_card") {
                    CampusFitCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            uiState.todayActivities.forEachIndexed { index, entry ->
                                ActivityEntryRow(
                                    entry = entry,
                                    onDelete = { onDeleteActivity(entry.id) },
                                )
                                if (index < uiState.todayActivities.lastIndex) {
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

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
