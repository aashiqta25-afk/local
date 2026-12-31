package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ClearAllDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivitySheet
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeekScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MutedGreen
import com.example.ui.theme.OffWhiteBackground
import com.example.viewmodel.CampusFitViewModel
import kotlinx.coroutines.launch

private enum class CampusFitTab {
    TODAY,
    WEEK,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(
    viewModel: CampusFitViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTabName by rememberSaveable { mutableStateOf(CampusFitTab.TODAY.name) }
    var showLogSheet by rememberSaveable { mutableStateOf(false) }
    var showEditGoalDialog by rememberSaveable { mutableStateOf(false) }
    var showClearAllDialog by rememberSaveable { mutableStateOf(false) }

    val activeTab = runCatching { CampusFitTab.valueOf(activeTabName) }.getOrDefault(CampusFitTab.TODAY)

    fun handleDeleteActivity(entryId: String) {
        val deleted = viewModel.deleteActivity(entryId) ?: return
        val label = context.getString(deleted.type.labelRes)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Deleted $label (${deleted.minutes} min)",
                actionLabel = context.getString(R.string.undo),
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastDeletedActivity()
            } else {
                viewModel.clearLastDeletedActivity()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = OffWhiteBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepGreen,
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showClearAllDialog = true },
                        modifier = Modifier.testTag("clear_all_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.clear_all_cd),
                            tint = MutedGreen,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OffWhiteBackground,
                    titleContentColor = DeepGreen,
                ),
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = DeepGreen,
                    contentColor = OffWhiteBackground,
                    actionColor = LimeAccent,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CardWhite,
                tonalElevation = 0.dp,
            ) {
                NavigationBarItem(
                    selected = activeTab == CampusFitTab.TODAY,
                    onClick = { activeTabName = CampusFitTab.TODAY.name },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == CampusFitTab.TODAY) {
                                Icons.Rounded.Today
                            } else {
                                Icons.Outlined.Today
                            },
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_today),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepGreen,
                        selectedTextColor = DeepGreen,
                        indicatorColor = LimeAccent,
                        unselectedIconColor = MutedGreen,
                        unselectedTextColor = MutedGreen,
                    ),
                    modifier = Modifier.testTag("tab_today"),
                )

                NavigationBarItem(
                    selected = activeTab == CampusFitTab.WEEK,
                    onClick = { activeTabName = CampusFitTab.WEEK.name },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == CampusFitTab.WEEK) {
                                Icons.Rounded.BarChart
                            } else {
                                Icons.Outlined.BarChart
                            },
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_week),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepGreen,
                        selectedTextColor = DeepGreen,
                        indicatorColor = LimeAccent,
                        unselectedIconColor = MutedGreen,
                        unselectedTextColor = MutedGreen,
                    ),
                    modifier = Modifier.testTag("tab_week"),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (activeTab) {
                CampusFitTab.TODAY -> TodayScreen(
                    uiState = uiState,
                    onOpenLogSheet = { showLogSheet = true },
                    onOpenEditGoal = { showEditGoalDialog = true },
                    onAddWater = { viewModel.addWater() },
                    onUndoWater = { viewModel.undoLastWaterToday() },
                    onDeleteActivity = ::handleDeleteActivity,
                )

                CampusFitTab.WEEK -> WeekScreen(
                    uiState = uiState,
                    onSelectDate = { viewModel.selectWeekDate(it) },
                    onDeleteActivity = ::handleDeleteActivity,
                )
            }
        }
    }

    if (showLogSheet) {
        LogActivitySheet(
            onDismiss = { showLogSheet = false },
            onSave = { type, rawMinutes ->
                viewModel.addActivity(type, rawMinutes)
            },
        )
    }

    if (showEditGoalDialog) {
        EditGoalDialog(
            currentGoalMinutes = uiState.dailyGoalMinutes,
            onDismiss = { showEditGoalDialog = false },
            onSaveGoal = { rawGoal -> viewModel.updateDailyGoal(rawGoal) },
        )
    }

    if (showClearAllDialog) {
        ClearAllDialog(
            onDismiss = { showClearAllDialog = false },
            onConfirmClear = {
                viewModel.clearAllData()
                showClearAllDialog = false
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = "All data cleared",
                        duration = SnackbarDuration.Short,
                    )
                }
            },
        )
    }
}
