package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.AppTab
import com.example.domain.util.SimpleDate
import com.example.ui.components.DeletePeriodConfirmDialog
import com.example.ui.components.PeriodFormSheet
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireTintSoft
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SteelBlue
import com.example.ui.viewmodel.DiaryViewModel

@Composable
fun PeriodDiaryApp(
    viewModel: DiaryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val csvExporterLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                val csvData = viewModel.buildCsvBackup()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                    out.write(csvData.toByteArray(Charsets.UTF_8))
                }
                viewModel.showMessage("Backup CSV berhasil disimpan.")
            } catch (_: Exception) {
                viewModel.showMessage("Gagal menulis file CSV. Silakan coba lagi.")
            }
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    if (state.isInitializing) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundIce),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SapphireBlue)
        }
        return
    }

    val activeSession = state.session
    if (activeSession == null) {
        AuthScreen(
            isSupabaseConfigured = state.isSupabaseConfigured,
            isLoading = state.authLoading,
            errorMessage = state.authError,
            infoMessage = state.authInfoMessage,
            onSignIn = viewModel::signIn,
            onSignUp = viewModel::signUp,
            onClearMessages = viewModel::clearAuthMessages
        )
        return
    }

    if (state.currentTab != AppTab.HOME) {
        BackHandler {
            viewModel.selectTab(AppTab.HOME)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        val useRail = maxWidth >= 600.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            when (state.currentTab) {
                AppTab.HOME -> DashboardScreen(
                    userEmail = activeSession.email,
                    dashboard = state.dashboard,
                    isLoading = state.isLoadingEntries,
                    dataError = state.dataError,
                    onLogPeriodClick = { viewModel.openCreateForm() },
                    onEditEntry = viewModel::openEditForm,
                    onOpenHistory = { viewModel.selectTab(AppTab.HISTORY) },
                    onRefresh = viewModel::refreshEntries,
                    onSignOut = viewModel::signOut,
                    modifier = contentModifier
                )
                AppTab.CALENDAR -> CalendarScreen(
                    year = state.calendarYear,
                    month = state.calendarMonth,
                    today = state.today,
                    entries = state.entries,
                    predictedDates = state.predictedDates,
                    selectedDate = state.selectedCalendarDate,
                    availableYears = state.availableYears,
                    onNavigateMonth = viewModel::navigateCalendarMonth,
                    onSelectYearMonth = viewModel::setCalendarYearMonth,
                    onSelectDate = viewModel::selectCalendarDate,
                    onAddOnDate = { viewModel.openCreateForm(it) },
                    onEditEntry = viewModel::openEditForm,
                    onDeleteEntry = viewModel::requestDeleteEntry,
                    modifier = contentModifier
                )
                AppTab.HISTORY -> HistoryScreen(
                    selectedYear = state.selectedHistoryYear,
                    availableYears = state.availableYears,
                    months = state.yearHistory,
                    expandedMonth = state.selectedHistoryMonth,
                    totalAllEntries = state.entries.size,
                    onSelectYear = viewModel::selectHistoryYear,
                    onToggleMonth = viewModel::selectHistoryMonth,
                    onAddInMonth = { viewModel.openCreateForm(it) },
                    onEditEntry = viewModel::openEditForm,
                    onDeleteEntry = viewModel::requestDeleteEntry,
                    onExportCsv = {
                        val fileName = "my-period-diary-${SimpleDate.today().toIsoString()}.csv"
                        csvExporterLauncher.launch(fileName)
                    },
                    modifier = contentModifier
                )
                AppTab.ANALYSIS -> AnalysisScreen(
                    analytics = state.analytics,
                    onLogPeriodClick = { viewModel.openCreateForm() },
                    modifier = contentModifier
                )
                AppTab.LOG -> Unit
            }
        }

        if (useRail) {
            Scaffold(
                containerColor = BackgroundIce,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val isSelected = state.currentTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab = tab, isSelected = isSelected) },
                                label = {
                                    Text(
                                        text = if (tab == AppTab.LOG) "Catat" else tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SapphireBlue,
                                    selectedTextColor = SapphireBlue,
                                    indicatorColor = SapphireTintSoft,
                                    unselectedIconColor = SteelBlue,
                                    unselectedTextColor = SteelBlue
                                ),
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                    mainContent(
                        Modifier
                            .weight(1f)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = BackgroundIce,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    Column(modifier = Modifier.background(PureWhite)) {
                        HorizontalDivider(color = SilverBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val isSelected = state.currentTab == tab
                                val isLogAction = tab == AppTab.LOG
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        if (isLogAction) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = SapphireBlue,
                                                modifier = Modifier.size(38.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Catat Haid",
                                                        tint = PureWhite,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            TabIcon(tab = tab, isSelected = isSelected)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = if (isLogAction) "Catat" else tab.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SapphireBlue,
                                        selectedTextColor = SapphireBlue,
                                        indicatorColor = SapphireTintSoft,
                                        unselectedIconColor = SteelBlue,
                                        unselectedTextColor = SteelBlue
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                mainContent(Modifier.padding(innerPadding))
            }
        }
    }

    state.formMode?.let { mode ->
        PeriodFormSheet(
            mode = mode,
            isMutating = state.isMutating,
            errorMessage = state.formError,
            onSave = viewModel::savePeriodEntry,
            onDeleteRequest = viewModel::requestDeleteEntry,
            onDismiss = viewModel::dismissForm
        )
    }

    state.entryPendingDelete?.let { entry ->
        DeletePeriodConfirmDialog(
            entry = entry,
            isMutating = state.isMutating,
            onConfirm = viewModel::confirmDeleteEntry,
            onDismiss = viewModel::cancelDeleteEntry
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, isSelected: Boolean) {
    val icon = when (tab) {
        AppTab.HOME -> if (isSelected) Icons.Rounded.Home else Icons.Outlined.Home
        AppTab.CALENDAR -> if (isSelected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
        AppTab.LOG -> Icons.Rounded.Add
        AppTab.HISTORY -> if (isSelected) Icons.Rounded.History else Icons.Outlined.History
        AppTab.ANALYSIS -> if (isSelected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
    }
    Icon(imageVector = icon, contentDescription = tab.label)
}
