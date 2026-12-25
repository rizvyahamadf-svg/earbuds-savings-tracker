package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SavingsRepository
import com.example.data.SavingsTransaction
import com.example.data.ThemeMode
import com.example.data.TransactionType
import com.example.data.UserSettings
import com.example.domain.BalanceSummary
import com.example.domain.EarbudProgress
import com.example.domain.PurchaseEta
import com.example.domain.SavingsCalculator
import com.example.domain.WeekDayStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

enum class HistoryFilter {
    ALL,
    DEPOSITS,
    WITHDRAWALS,
}

sealed interface SavingsUiEvent {
    data class ShowTransactionAdded(
        val transaction: SavingsTransaction,
        val messageResType: TransactionType,
        val amountFormatted: String,
    ) : SavingsUiEvent

    data object ShowTransactionUndone : SavingsUiEvent
    data class ShowSimpleMessage(val text: String) : SavingsUiEvent
}

data class SavingsUiState(
    val isLoading: Boolean = true,
    val balance: BalanceSummary = BalanceSummary(0, 0, 0),
    val settings: UserSettings = UserSettings(),
    val oraimoProgress: EarbudProgress = SavingsCalculator.calculateProgress(
        0,
        UserSettings.DEFAULT_ORAIMO_TARGET,
    ),
    val qcyProgress: EarbudProgress = SavingsCalculator.calculateProgress(
        0,
        UserSettings.DEFAULT_QCY_TARGET,
    ),
    val oraimoEta: PurchaseEta = SavingsCalculator.calculateEta(
        totalSaved = 0,
        targetAmount = UserSettings.DEFAULT_ORAIMO_TARGET,
        dailyRate = UserSettings.DEFAULT_DAILY_RATE,
        today = LocalDate.now(),
    ),
    val qcyEta: PurchaseEta = SavingsCalculator.calculateEta(
        totalSaved = 0,
        targetAmount = UserSettings.DEFAULT_QCY_TARGET,
        dailyRate = UserSettings.DEFAULT_DAILY_RATE,
        today = LocalDate.now(),
    ),
    val weeklyStrip: List<WeekDayStatus> = emptyList(),
    val streakDays: Int = 0,
    val today: LocalDate = LocalDate.now(),
    val isTodayFriday: Boolean = LocalDate.now().dayOfWeek == DayOfWeek.FRIDAY,
    val hasSavedToday: Boolean = false,
    val transactions: List<SavingsTransaction> = emptyList(),
    val filteredTransactions: List<SavingsTransaction> = emptyList(),
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
)

class SavingsViewModel(
    private val repository: SavingsRepository,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {

    private val historyFilterFlow = MutableStateFlow(HistoryFilter.ALL)

    private val _events = Channel<SavingsUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<SavingsUiState> = combine(
        repository.transactions,
        repository.settings,
        historyFilterFlow,
    ) { transactions, settings, filter ->
        val today = repository.todayDate(zoneId)
        val balance = SavingsCalculator.calculateBalanceSummary(transactions)
        val hasSavedToday = SavingsCalculator.hasSavedOnDate(transactions, today, zoneId)
        val filtered = when (filter) {
            HistoryFilter.ALL -> transactions
            HistoryFilter.DEPOSITS -> transactions.filter { it.type == TransactionType.DEPOSIT }
            HistoryFilter.WITHDRAWALS -> transactions.filter { it.type == TransactionType.WITHDRAW }
        }

        SavingsUiState(
            isLoading = false,
            balance = balance,
            settings = settings,
            oraimoProgress = SavingsCalculator.calculateProgress(
                balance.totalSaved,
                settings.oraimoTarget,
            ),
            qcyProgress = SavingsCalculator.calculateProgress(
                balance.totalSaved,
                settings.qcyTarget,
            ),
            oraimoEta = SavingsCalculator.calculateEta(
                totalSaved = balance.totalSaved,
                targetAmount = settings.oraimoTarget,
                dailyRate = settings.dailySavingRate,
                today = today,
                hasSavedToday = hasSavedToday,
            ),
            qcyEta = SavingsCalculator.calculateEta(
                totalSaved = balance.totalSaved,
                targetAmount = settings.qcyTarget,
                dailyRate = settings.dailySavingRate,
                today = today,
                hasSavedToday = hasSavedToday,
            ),
            weeklyStrip = SavingsCalculator.calculateWeeklyStrip(transactions, today, zoneId),
            streakDays = SavingsCalculator.calculateStreak(transactions, today, zoneId),
            today = today,
            isTodayFriday = today.dayOfWeek == DayOfWeek.FRIDAY,
            hasSavedToday = hasSavedToday,
            transactions = transactions,
            filteredTransactions = filtered,
            historyFilter = filter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SavingsUiState(),
    )

    fun quickDeposit(amount: Int) {
        addTransaction(amount = amount, type = TransactionType.DEPOSIT, note = "Quick deposit")
    }

    fun addTransaction(amount: Int, type: TransactionType, note: String) {
        if (amount <= 0) return
        viewModelScope.launch {
            val saved = repository.recordTransaction(
                amount = amount,
                type = type,
                note = note,
                zoneId = zoneId,
            )
            _events.send(
                SavingsUiEvent.ShowTransactionAdded(
                    transaction = saved,
                    messageResType = type,
                    amountFormatted = SavingsCalculator.formatBdt(amount),
                )
            )
        }
    }

    fun undoTransaction(transaction: SavingsTransaction) {
        viewModelScope.launch {
            repository.deleteTransactionById(transaction.id)
            _events.send(SavingsUiEvent.ShowTransactionUndone)
        }
    }

    fun deleteTransaction(transaction: SavingsTransaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun setDailyRate(rate: Int) {
        if (rate !in UserSettings.DAILY_RATE_OPTIONS) return
        viewModelScope.launch {
            repository.updateDailyRate(rate)
        }
    }

    fun updateOraimoTarget(amount: Int) {
        if (amount < 100) return
        viewModelScope.launch {
            repository.updateOraimoTarget(amount)
        }
    }

    fun updateQcyTarget(amount: Int) {
        if (amount < 100) return
        viewModelScope.launch {
            repository.updateQcyTarget(amount)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        historyFilterFlow.value = filter
    }
}

class SavingsViewModelFactory(
    private val repository: SavingsRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavingsViewModel::class.java)) {
            return SavingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
