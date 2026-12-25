package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PreferencesManager
import com.example.data.SavingsDatabase
import com.example.data.SavingsRepository
import com.example.data.SavingsTransaction
import com.example.data.ThemeMode
import com.example.data.TransactionType
import com.example.data.UserSettings
import com.example.ui.screens.CustomTransactionDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeleteTransactionDialog
import com.example.ui.screens.EditTargetDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.theme.EarbudsSavingsTheme
import com.example.ui.theme.EarbudsTheme
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.SavingsUiEvent
import com.example.ui.viewmodel.SavingsViewModel
import com.example.ui.viewmodel.SavingsViewModelFactory

private enum class AppTab {
    DASHBOARD,
    HISTORY,
}

private enum class TargetBeingEdited {
    ORAIMO,
    QCY,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = SavingsDatabase.getInstance(applicationContext)
        val preferencesManager = PreferencesManager(applicationContext)
        val repository = SavingsRepository(
            transactionDao = database.transactionDao(),
            preferencesManager = preferencesManager,
        )
        val factory = SavingsViewModelFactory(repository)

        setContent {
            val viewModel: SavingsViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val useDarkTheme = when (uiState.settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            EarbudsSavingsTheme(darkTheme = useDarkTheme) {
                EarbudsSavingsRoot(
                    viewModel = viewModel,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EarbudsSavingsRoot(viewModel: SavingsViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var editingTarget by remember { mutableStateOf<TargetBeingEdited?>(null) }
    var pendingDeleteTransaction by remember { mutableStateOf<SavingsTransaction?>(null) }

    val depositMsgTemplate = stringResource(R.string.deposit_added_msg)
    val withdrawMsgTemplate = stringResource(R.string.withdraw_added_msg)
    val undoLabel = stringResource(R.string.undo_action)
    val undoneMsg = stringResource(R.string.entry_undone_msg)

    // Back handler returns from History tab to Dashboard
    BackHandler(enabled = currentTab != AppTab.DASHBOARD) {
        currentTab = AppTab.DASHBOARD
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SavingsUiEvent.ShowTransactionAdded -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val msg = if (event.messageResType == TransactionType.DEPOSIT) {
                        String.format(depositMsgTemplate, event.amountFormatted)
                    } else {
                        String.format(withdrawMsgTemplate, event.amountFormatted)
                    }
                    val result = snackbarHostState.showSnackbar(
                        message = msg,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoTransaction(event.transaction)
                    }
                }
                SavingsUiEvent.ShowTransactionUndone -> {
                    snackbarHostState.showSnackbar(
                        message = undoneMsg,
                        duration = SnackbarDuration.Short,
                    )
                }
                is SavingsUiEvent.ShowSimpleMessage -> {
                    snackbarHostState.showSnackbar(
                        message = event.text,
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (currentTab == AppTab.DASHBOARD) {
                            stringResource(R.string.app_name)
                        } else {
                            stringResource(R.string.history_title)
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.settings_desc),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                NavigationBarItem(
                    selected = currentTab == AppTab.DASHBOARD,
                    onClick = { currentTab = AppTab.DASHBOARD },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.DASHBOARD) {
                                Icons.Rounded.Home
                            } else {
                                Icons.Outlined.Home
                            },
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.nav_dashboard)) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = EarbudsTheme.colors.oraimoContainer,
                        selectedIconColor = EarbudsTheme.colors.oraimoOnContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.testTag("nav_dashboard_tab"),
                )
                NavigationBarItem(
                    selected = currentTab == AppTab.HISTORY,
                    onClick = { currentTab = AppTab.HISTORY },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.HISTORY) {
                                Icons.Rounded.History
                            } else {
                                Icons.Outlined.History
                            },
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.nav_history)) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = EarbudsTheme.colors.oraimoContainer,
                        selectedIconColor = EarbudsTheme.colors.oraimoOnContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.testTag("nav_history_tab"),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Crossfade(
                targetState = currentTab,
                label = "main_tab_crossfade",
            ) { tab ->
                when (tab) {
                    AppTab.DASHBOARD -> DashboardScreen(
                        uiState = uiState,
                        onQuickAdd = { amount -> viewModel.quickDeposit(amount) },
                        onOpenCustomDialog = { showCustomDialog = true },
                        onEditOraimoTarget = { editingTarget = TargetBeingEdited.ORAIMO },
                        onEditQcyTarget = { editingTarget = TargetBeingEdited.QCY },
                        onSelectDailyRate = { rate -> viewModel.setDailyRate(rate) },
                        onOpenSettings = { showSettingsDialog = true },
                    )
                    AppTab.HISTORY -> HistoryScreen(
                        uiState = uiState,
                        onFilterChange = { filter -> viewModel.setHistoryFilter(filter) },
                        onRequestDelete = { tx -> pendingDeleteTransaction = tx },
                    )
                }
            }
        }
    }

    if (showCustomDialog) {
        CustomTransactionDialog(
            currentTotalSaved = uiState.balance.totalSaved,
            onDismiss = { showCustomDialog = false },
            onConfirm = { amount, type, note ->
                viewModel.addTransaction(amount = amount, type = type, note = note)
                showCustomDialog = false
            },
        )
    }

    when (editingTarget) {
        TargetBeingEdited.ORAIMO -> EditTargetDialog(
            earbudName = stringResource(R.string.earbud_oraimo_name),
            currentTarget = uiState.settings.oraimoTarget,
            defaultTarget = UserSettings.DEFAULT_ORAIMO_TARGET,
            onDismiss = { editingTarget = null },
            onSave = { newTarget ->
                viewModel.updateOraimoTarget(newTarget)
                editingTarget = null
            },
        )
        TargetBeingEdited.QCY -> EditTargetDialog(
            earbudName = stringResource(R.string.earbud_qcy_name),
            currentTarget = uiState.settings.qcyTarget,
            defaultTarget = UserSettings.DEFAULT_QCY_TARGET,
            onDismiss = { editingTarget = null },
            onSave = { newTarget ->
                viewModel.updateQcyTarget(newTarget)
                editingTarget = null
            },
        )
        null -> Unit
    }

    pendingDeleteTransaction?.let { tx ->
        DeleteTransactionDialog(
            transaction = tx,
            onDismiss = { pendingDeleteTransaction = null },
            onConfirm = {
                viewModel.deleteTransaction(tx)
                pendingDeleteTransaction = null
            },
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = uiState.settings,
            onDismiss = { showSettingsDialog = false },
            onEditOraimo = { editingTarget = TargetBeingEdited.ORAIMO },
            onEditQcy = { editingTarget = TargetBeingEdited.QCY },
            onSelectTheme = { mode -> viewModel.updateThemeMode(mode) },
        )
    }
}
