package com.example.expensedashboard

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.expensedashboard.data.AppSettings
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// ---------------------------------------------------------------------------
// One NavKey per screen
// ---------------------------------------------------------------------------

@Serializable
data object DashboardKey : NavKey

@Serializable
data class DetailKey(val expenseId: String) : NavKey

/** expenseId = null opens an empty form (Add); an id opens it filled in (Edit). */
@Serializable
data class FormKey(val expenseId: String? = null) : NavKey

/** Lab 7: Settings, opened from the gear on the Dashboard (a child screen, not a tab). */
@Serializable
data object SettingsKey : NavKey

// ---------------------------------------------------------------------------
// The app: owns the list, the back stack, and the events
// ---------------------------------------------------------------------------

@Composable
fun ExpenseNavApp(
    viewModel: ExpenseViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    openDashboardSignal: Int = 0
) {
    // Saved with the instance state, so a rotation keeps the same screen open.
    val backStack = rememberNavBackStack(DashboardKey)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val savedMessage = stringResource(R.string.expense_saved)
    val deletedMessage = stringResource(R.string.expense_deleted)
    val undoLabel = stringResource(R.string.undo)
    val saveFailedMessage = stringResource(R.string.save_failed)
    val deleteFailedMessage = stringResource(R.string.delete_failed)
    val undoFailedMessage = stringResource(R.string.undo_failed)
    val exportFailedMessage = stringResource(R.string.export_failed)
    val exportDoneTemplate = stringResource(R.string.export_done)

    // Lab 6: the one UI state for the screen, from the ViewModel.
    val uiState = viewModel.uiState

    // Lab 7: the saved settings (DataStore). Defaults until DataStore has been read.
    val loadedSettings by settingsViewModel.settings.collectAsState()
    val settings = loadedSettings ?: AppSettings()

    // Lab 8 Part 1: ask once at the first start; the app keeps working if the user says no.
    val notifications = rememberNotificationPermission(
        askOnStart = loadedSettings?.notificationPromptShown == false,
        onAsked = { settingsViewModel.setNotificationPromptShown() }
    )
    val receiptSavedMessage = stringResource(R.string.receipt_saved)
    val receiptFailedMessage = stringResource(R.string.receipt_failed)

    // Lab 8 Part 2: a tap on the budget warning opens the Dashboard, from any screen.
    LaunchedEffect(openDashboardSignal) {
        if (openDashboardSignal > 0) {
            backStack.removeAll { it !is DashboardKey }
            if (backStack.isEmpty()) backStack.add(DashboardKey)
        }
    }

    fun showMessage(text: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(text)
        }
    }

    /** Removes every Detail and Form screen for this expense, so Back never shows it again. */
    fun removeScreensFor(id: String) {
        backStack.removeAll { key ->
            (key is DetailKey && key.expenseId == id) || (key is FormKey && key.expenseId == id)
        }
        if (backStack.isEmpty()) backStack.add(DashboardKey)
    }

    fun deleteWithUndo(expense: Expense) {
        removeScreensFor(expense.id)
        // DELETE. Room removes the expense only once the API accepts it.
        viewModel.delete(expense) { ok ->
            if (!ok) {
                showMessage(deleteFailedMessage)
                return@delete
            }
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = deletedMessage,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    // Undo sends the same expense back with POST.
                    viewModel.restore(expense) { restored ->
                        if (!restored) showMessage(undoFailedMessage)
                    }
                }
            }
        }
    }

    fun closeTopScreen() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = { closeTopScreen() },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            // Forward: the new screen slides in from the right.
            transitionSpec = {
                slideInHorizontally(initialOffsetX = { it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { -it })
            },
            // Back: the top screen (e.g. Detail) slides out to the right.
            popTransitionSpec = {
                slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
            },
            predictivePopTransitionSpec = {
                slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
            },
            entryProvider = entryProvider {

                entry<DashboardKey> {
                    // Part 4: rememberSaveable keeps the chosen category through a rotation.
                    var selectedCategory by rememberSaveable { mutableStateOf(FILTER_ALL) }

                    DashboardScreen(
                        uiState = uiState,
                        onRetry = { viewModel.refresh() },
                        defaultCurrency = settings.defaultCurrency,
                        monthlyBudgetUsd = settings.monthlyBudgetUsd,
                        onSettingsClick = {
                            if (backStack.lastOrNull() !is SettingsKey) backStack.add(SettingsKey)
                        },
                        notificationsEnabled = notifications.enabled,
                        onTurnOnNotifications = notifications.turnOn,
                        selectedCategory = selectedCategory,
                        onCategorySelected = { selectedCategory = it },
                        onAddClick = {
                            if (backStack.lastOrNull() !is FormKey) backStack.add(FormKey())
                        },
                        onExpenseClick = { expense ->
                            if (backStack.lastOrNull() !is DetailKey) backStack.add(DetailKey(expense.id))
                        },
                        onDeleteExpense = { deleteWithUndo(it) }
                    )
                }

                entry<DetailKey> { key ->
                    if (uiState !is ExpensesUiState.Success) {
                        LoadStateScreen(
                            title = stringResource(R.string.detail_title),
                            uiState = uiState,
                            onBack = { closeTopScreen() },
                            onRetry = { viewModel.refresh() }
                        )
                    } else {
                        val lastSeen = remember { LastSeen() }
                        val found = viewModel.find(key.expenseId)
                        if (found != null) lastSeen.expense = found
                        // While this screen slides out after a delete, keep showing the old content.
                        val isLeaving = key !in backStack
                        val expense = found ?: if (isLeaving) lastSeen.expense else null

                        if (expense == null) {
                            ExpenseNotFoundScreen(
                                title = stringResource(R.string.detail_title),
                                onBack = { closeTopScreen() }
                            )
                        } else {
                            DetailScreen(
                                expense = expense,
                                receiptFile = viewModel.receiptFile(expense.id),
                                receiptVersion = viewModel.receiptVersion,
                                onReceiptPicked = { photo ->
                                    viewModel.attachReceipt(expense.id, photo) { ok ->
                                        showMessage(if (ok) receiptSavedMessage else receiptFailedMessage)
                                    }
                                },
                                onBack = { closeTopScreen() },
                                onEdit = { backStack.add(FormKey(expense.id)) },
                                onConfirmDelete = { deleteWithUndo(expense) }
                            )
                        }
                    }
                }

                entry<FormKey> { key ->
                    val existing = key.expenseId?.let { viewModel.find(it) }
                    when {
                        uiState !is ExpensesUiState.Success -> LoadStateScreen(
                            title = stringResource(
                                if (key.expenseId == null) R.string.form_add_title else R.string.form_edit_title
                            ),
                            uiState = uiState,
                            onBack = { closeTopScreen() },
                            onRetry = { viewModel.refresh() }
                        )

                        key.expenseId != null && existing == null -> ExpenseNotFoundScreen(
                            title = stringResource(R.string.form_edit_title),
                            onBack = { closeTopScreen() }
                        )

                        else -> {
                            val formState = rememberSaveable(saver = ExpenseFormState.Saver) {
                                if (existing == null) ExpenseFormState.forNew(settings.defaultCurrency)
                                else ExpenseFormState.forEdit(existing)
                            }
                            ExpenseFormScreen(
                                state = formState,
                                onSave = { expense ->
                                    // POST for a new expense, PUT for an edit. The list shows it at once.
                                    viewModel.save(expense) { ok ->
                                        showMessage(if (ok) savedMessage else saveFailedMessage)
                                    }
                                    closeTopScreen()   // the form is gone from the back stack
                                },
                                onClose = { closeTopScreen() }
                            )
                        }
                    }
                }

                entry<SettingsKey> {
                    var isExporting by remember { mutableStateOf(false) }
                    val current = loadedSettings
                    if (current == null) {
                        LoadStateScreen(
                            title = stringResource(R.string.settings_title),
                            uiState = ExpensesUiState.Loading,
                            onBack = { closeTopScreen() },
                            onRetry = {}
                        )
                    } else {
                        SettingsScreen(
                            settings = current,
                            isExporting = isExporting,
                            language = currentAppLanguage(),
                            onLanguageChange = { setAppLanguage(it) },
                            onBack = { closeTopScreen() },
                            onCurrencyChange = { settingsViewModel.setDefaultCurrency(it) },
                            onThemeChange = { settingsViewModel.setTheme(it) },
                            onBudgetChange = { settingsViewModel.setMonthlyBudgetUsd(it) },
                            onExport = {
                                isExporting = true
                                settingsViewModel.exportExpenses { result ->
                                    isExporting = false
                                    showMessage(
                                        when (result) {
                                            is ExportResult.Success ->
                                                exportDoneTemplate.format(result.count, result.location)
                                            ExportResult.Failure -> exportFailedMessage
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            }
        )

        // One Snackbar host for every screen; it sits above the FAB on the Dashboard.
        val fabClearance =
            if (backStack.lastOrNull() is DashboardKey) dimensionResource(R.dimen.snackbar_fab_clearance)
            else dimensionResource(R.dimen.no_spacing)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = fabClearance)
        )
    }
}

/**
 * Shown by Detail and Form if the list is not loaded yet (for example after the app
 * was restarted on that screen): the same D10 loading view or D11 error with Retry.
 */
@Composable
private fun LoadStateScreen(
    title: String,
    uiState: ExpensesUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(topBar = { BackTopBar(title = title, onBack = onBack) }) { innerPadding ->
        if (uiState is ExpensesUiState.Error) {
            ErrorView(onRetry = onRetry, modifier = Modifier.padding(innerPadding))
        } else {
            LoadingView(modifier = Modifier.padding(innerPadding))
        }
    }
}

/** Remembers the last version of an expense, so a Detail screen sliding out after a delete keeps its content. */
private class LastSeen {
    var expense: Expense? = null
}
