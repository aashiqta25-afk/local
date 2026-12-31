package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityEntry
import com.example.model.ActivityType
import com.example.model.DateKeys
import com.example.model.DaySummary
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MutedGreen
import com.example.ui.theme.OffWhiteBackground
import com.example.ui.theme.SoftSageSurface
import com.example.ui.theme.TrackSage
import com.example.viewmodel.CampusFitViewModel
import com.example.viewmodel.MinutesValidation

fun ActivityType.icon(): ImageVector = when (this) {
    ActivityType.WALKING -> Icons.AutoMirrored.Rounded.DirectionsWalk
    ActivityType.CYCLING -> Icons.AutoMirrored.Rounded.DirectionsBike
    ActivityType.BADMINTON -> Icons.Rounded.SportsTennis
    ActivityType.GYM -> Icons.Rounded.FitnessCenter
    ActivityType.OTHER -> Icons.Rounded.Bolt
}

@Composable
fun CampusFitCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = CardWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        content()
    }
}

@Composable
fun ActivityProgressRing(
    activeMinutes: Int,
    goalMinutes: Int,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val clampedTarget = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
        label = "activity_ring_sweep",
    )
    val ringDescription = if (activeMinutes >= goalMinutes) {
        "$activeMinutes active minutes today, goal of $goalMinutes minutes reached, ring full"
    } else {
        "$activeMinutes of $goalMinutes active minutes today"
    }

    Box(
        modifier = modifier.size(188.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(188.dp)
                .padding(8.dp)
                .semantics {
                    contentDescription = ringDescription
                },
        ) {
            val strokePx = 18.dp.toPx()
            val arcDiameter = size.minDimension - strokePx
            val topLeft = Offset(
                x = (size.width - arcDiameter) / 2f,
                y = (size.height - arcDiameter) / 2f,
            )
            val arcSize = Size(arcDiameter, arcDiameter)
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)

            // Flat muted track.
            drawArc(
                color = TrackSage,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke,
            )

            // Flat lime progress arc capped at 100%.
            if (animatedProgress > 0f) {
                drawArc(
                    color = LimeAccent,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = activeMinutes.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = DeepGreen,
                maxLines = 1,
                modifier = Modifier.testTag("today_active_minutes_value"),
            )
            Text(
                text = "min active",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedGreen,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun ActivityEntryRow(
    entry: ActivityEntry,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(entry.type.labelRes)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SoftSageSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = entry.type.icon(),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = DeepGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (entry.minutes == 1) "1 minute" else "${entry.minutes} minutes",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGreen,
            )
        }

        Text(
            text = "${entry.minutes} min",
            style = MaterialTheme.typography.titleLarge,
            color = DeepGreen,
            modifier = Modifier.padding(end = 4.dp),
        )

        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_entry_${entry.id}"),
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete $label, ${entry.minutes} minutes",
                tint = MutedGreen,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
    onDismiss: () -> Unit,
    onSave: (ActivityType, String) -> MinutesValidation,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTypeName by rememberSaveable { mutableStateOf(ActivityType.WALKING.name) }
    var minutesInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var hasSubmitted by rememberSaveable { mutableStateOf(false) }

    val selectedType = ActivityType.fromNameOrNull(selectedTypeName) ?: ActivityType.WALKING

    fun attemptSave() {
        if (hasSubmitted) return
        when (val result = onSave(selectedType, minutesInput)) {
            is MinutesValidation.Valid -> {
                hasSubmitted = true
                onDismiss()
            }

            is MinutesValidation.Invalid -> {
                errorMessage = result.message
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OffWhiteBackground,
        contentColor = DeepGreen,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.log_activity),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepGreen,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_log_sheet_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close log activity sheet",
                        tint = MutedGreen,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Activity type",
                style = MaterialTheme.typography.titleSmall,
                color = MutedGreen,
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActivityType.entries.forEach { type ->
                    val isSelected = type == selectedType
                    val typeLabel = stringResource(type.labelRes)
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTypeName = type.name },
                        label = {
                            Text(
                                text = typeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = type.icon(),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardWhite,
                            labelColor = DeepGreen,
                            iconColor = MutedGreen,
                            selectedContainerColor = LimeAccent,
                            selectedLabelColor = DeepGreen,
                            selectedLeadingIconColor = DeepGreen,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = DeepGreen,
                            borderWidth = 1.dp,
                            selectedBorderWidth = 1.5.dp,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("activity_type_${type.name.lowercase()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = minutesInput,
                onValueChange = { next ->
                    minutesInput = next
                    if (errorMessage != null) errorMessage = null
                },
                label = { Text(stringResource(R.string.activity_duration_label)) },
                placeholder = { Text("e.g. 15") },
                singleLine = true,
                isError = errorMessage != null,
                supportingText = {
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = ErrorRed,
                            modifier = Modifier.testTag("activity_minutes_error"),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.activity_duration_helper),
                            color = MutedGreen,
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { attemptSave() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite,
                    errorContainerColor = CardWhite,
                    focusedBorderColor = DeepGreen,
                    unfocusedBorderColor = HairlineBorder,
                    focusedLabelColor = DeepGreen,
                    unfocusedLabelColor = MutedGreen,
                    cursorColor = DeepGreen,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_minutes_input"),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { attemptSave() },
                enabled = !hasSubmitted,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeAccent,
                    contentColor = DeepGreen,
                    disabledContainerColor = TrackSage,
                    disabledContentColor = MutedGreen,
                ),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("save_activity_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.save),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun EditGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onSaveGoal: (String) -> MinutesValidation,
) {
    var goalInput by rememberSaveable { mutableStateOf(currentGoalMinutes.toString()) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    fun attemptSave() {
        when (val result = onSaveGoal(goalInput)) {
            is MinutesValidation.Valid -> onDismiss()
            is MinutesValidation.Invalid -> errorMessage = result.message
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        titleContentColor = DeepGreen,
        textContentColor = DeepGreen,
        title = {
            Text(
                text = stringResource(R.string.edit_goal_title),
                style = MaterialTheme.typography.headlineMedium,
            )
        },
        text = {
            OutlinedTextField(
                value = goalInput,
                onValueChange = { next ->
                    goalInput = next
                    if (errorMessage != null) errorMessage = null
                },
                label = { Text(stringResource(R.string.daily_goal_label)) },
                singleLine = true,
                isError = errorMessage != null,
                supportingText = {
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = ErrorRed,
                            modifier = Modifier.testTag("goal_input_error"),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.daily_goal_helper),
                            color = MutedGreen,
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { attemptSave() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepGreen,
                    unfocusedBorderColor = HairlineBorder,
                    focusedLabelColor = DeepGreen,
                    cursorColor = DeepGreen,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_minutes_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = { attemptSave() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepGreen,
                    contentColor = OffWhiteBackground,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_goal_button"),
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_goal_button"),
            ) {
                Text(stringResource(R.string.cancel), color = MutedGreen)
            }
        },
    )
}

@Composable
fun ClearAllDialog(
    onDismiss: () -> Unit,
    onConfirmClear: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        titleContentColor = DeepGreen,
        textContentColor = MutedGreen,
        title = {
            Text(
                text = stringResource(R.string.clear_all_title),
                style = MaterialTheme.typography.headlineMedium,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.clear_all_message),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmClear,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed,
                    contentColor = CardWhite,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_clear_all_button"),
            ) {
                Text(stringResource(R.string.clear_all_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_clear_all_button"),
            ) {
                Text(stringResource(R.string.cancel), color = DeepGreen)
            }
        },
    )
}

@Composable
fun WeekBarChart(
    days: List<DaySummary>,
    selectedDateKey: String,
    dailyGoalMinutes: Int,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxScale = maxOf(
        dailyGoalMinutes,
        days.maxOfOrNull { it.activeMinutes } ?: 0,
        30,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { day ->
                val isSelected = day.dateKey == selectedDateKey
                val barFraction = if (day.activeMinutes == 0) {
                    0f
                } else {
                    (day.activeMinutes.toFloat() / maxScale.toFloat()).coerceIn(0.08f, 1f)
                }
                val barColor = when {
                    day.activeMinutes == 0 -> TrackSage
                    isSelected -> LimeAccent
                    else -> DeepGreen
                }
                val shortDay = if (day.isToday) {
                    "Today"
                } else {
                    DateKeys.formatShortWeekday(day.dateKey)
                }
                val dayNum = DateKeys.formatDayNumber(day.dateKey)
                val fullDate = DateKeys.formatFullDate(day.dateKey)
                val cd = "$fullDate: ${day.activeMinutes} active minutes, ${day.waterMl} milliliters water" +
                    if (isSelected) ", selected" else ""

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) SoftSageSurface else CardWhite)
                        .clickable(onClick = { onSelectDate(day.dateKey) })
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = cd
                            role = Role.Button
                            selected = isSelected
                        }
                        .testTag("week_bar_${day.dateKey}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = day.activeMinutes.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (day.activeMinutes > 0) DeepGreen else MutedGreen,
                        fontWeight = if (isSelected || day.activeMinutes > 0) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .then(
                                    if (day.activeMinutes == 0) {
                                        Modifier.height(6.dp)
                                    } else {
                                        Modifier.fillMaxHeight(barFraction)
                                    },
                                )
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(barColor),
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = shortDay,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected || day.isToday) DeepGreen else MutedGreen,
                        fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGreen,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = TrackSage, thickness = 1.dp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Tap any day to see entries & water",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGreen,
            )
            Text(
                text = "Goal: $dailyGoalMinutes min",
                style = MaterialTheme.typography.labelSmall,
                color = DeepGreen,
            )
        }
    }
}
