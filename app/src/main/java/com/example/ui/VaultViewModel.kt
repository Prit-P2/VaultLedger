package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CurrencyRateEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.VaultDatabase
import com.example.data.local.VaultRepository
import com.example.domain.CurrencyCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LedgerFilterType {
    ALL, INCOME, EXPENSE
}

data class CategorySpendSummary(
    val category: String,
    val amountBase: Double,
    val sharePercent: Float
)

data class VaultUiState(
    val isLoaded: Boolean = false,
    val baseCurrency: CurrencyRateEntity = CurrencyCatalog.defaultCurrencies.first(),
    val calculatorCurrency: CurrencyRateEntity = CurrencyCatalog.defaultCurrencies.first(),
    val converterFromCurrency: CurrencyRateEntity = CurrencyCatalog.defaultCurrencies.first(),
    val converterToCurrency: CurrencyRateEntity = CurrencyCatalog.defaultCurrencies[1],
    val currencies: List<CurrencyRateEntity> = CurrencyCatalog.defaultCurrencies,
    val ratesMap: Map<String, CurrencyRateEntity> = CurrencyCatalog.defaultCurrencies.associateBy { it.code },
    val lastRatesSyncMillis: Long? = null,
    val isSyncingRates: Boolean = false,
    val rateSyncMessage: String? = null,
    val allTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val searchQuery: String = "",
    val filterType: LedgerFilterType = LedgerFilterType.ALL,
    val selectedCategoryFilter: String? = null,
    val totalIncomeBase: Double = 0.0,
    val totalExpenseBase: Double = 0.0,
    val netBalanceBase: Double = 0.0,
    val savingsMarginPercent: Double = 0.0,
    val topExpenseCategories: List<CategorySpendSummary> = emptyList(),
    val goals: List<SavingsGoalEntity> = emptyList(),
    val totalGoalsSavedBase: Double = 0.0,
    val totalGoalsTargetBase: Double = 0.0
)

class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VaultRepository

    private val _searchQuery = MutableStateFlow("")
    private val _filterType = MutableStateFlow(LedgerFilterType.ALL)
    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    private val _isSyncingRates = MutableStateFlow(false)
    private val _rateSyncMessage = MutableStateFlow<String?>(null)

    init {
        val db = VaultDatabase.getInstance(application)
        val prefs = PreferencesManager(application)
        repository = VaultRepository(db.vaultDao(), prefs)
        viewModelScope.launch {
            repository.ensureCurrenciesSeeded()
        }
    }

    private data class PrefsBundle(
        val baseCode: String,
        val calcCode: String,
        val fromCode: String,
        val toCode: String,
        val lastSyncMillis: Long?
    )

    private val prefsFlow = combine(
        repository.baseCurrencyCode,
        repository.calculatorCurrencyCode,
        repository.converterFromCode,
        repository.converterToCode,
        repository.lastRatesSyncMillis
    ) { base, calc, from, to, lastSync ->
        PrefsBundle(base, calc, from, to, lastSync)
    }

    private data class FilterAndSyncBundle(
        val query: String,
        val type: LedgerFilterType,
        val category: String?,
        val isSyncing: Boolean,
        val syncMessage: String?
    )

    private val filterAndSyncFlow = combine(
        _searchQuery,
        _filterType,
        _selectedCategoryFilter,
        _isSyncingRates,
        _rateSyncMessage
    ) { q, t, c, syncing, msg ->
        FilterAndSyncBundle(q, t, c, syncing, msg)
    }

    val uiState: StateFlow<VaultUiState> = combine(
        repository.transactions,
        repository.goals,
        repository.currencies,
        prefsFlow,
        filterAndSyncFlow
    ) { transactions, goals, currencies, prefs, uiBundle ->
        val activeCurrencies = currencies.ifEmpty { CurrencyCatalog.defaultCurrencies }
        val ratesMap = activeCurrencies.associateBy { it.code }
        val baseCurrency = CurrencyCatalog.getCurrency(prefs.baseCode, ratesMap)
        val calcCurrency = CurrencyCatalog.getCurrency(prefs.calcCode, ratesMap)
        val fromCurrency = CurrencyCatalog.getCurrency(prefs.fromCode, ratesMap)
        val toCurrency = CurrencyCatalog.getCurrency(prefs.toCode, ratesMap)

        var incomeBase = 0.0
        var expenseBase = 0.0
        val expenseByCategory = mutableMapOf<String, Double>()

        transactions.forEach { tx ->
            val converted = CurrencyCatalog.convert(
                amount = tx.amount,
                fromCode = tx.currencyCode,
                toCode = baseCurrency.code,
                ratesMap = ratesMap
            )
            if (tx.type == TransactionType.INCOME.name) {
                incomeBase += converted
            } else {
                expenseBase += converted
                expenseByCategory[tx.category] = (expenseByCategory[tx.category] ?: 0.0) + converted
            }
        }

        val netBase = incomeBase - expenseBase
        val marginPct = if (incomeBase > 0.0) (netBase / incomeBase) * 100.0 else 0.0

        val topCategories = if (expenseBase > 0.0) {
            expenseByCategory.entries
                .sortedByDescending { it.value }
                .take(4)
                .map { (cat, amt) ->
                    CategorySpendSummary(
                        category = cat,
                        amountBase = amt,
                        sharePercent = ((amt / expenseBase) * 100.0).toFloat()
                    )
                }
        } else {
            emptyList()
        }

        val filtered = transactions.filter { tx ->
            val matchesType = when (uiBundle.type) {
                LedgerFilterType.ALL -> true
                LedgerFilterType.INCOME -> tx.type == TransactionType.INCOME.name
                LedgerFilterType.EXPENSE -> tx.type == TransactionType.EXPENSE.name
            }
            val matchesCategory = uiBundle.category == null || tx.category == uiBundle.category
            val q = uiBundle.query.trim()
            val matchesQuery = q.isEmpty() ||
                tx.title.contains(q, ignoreCase = true) ||
                tx.category.contains(q, ignoreCase = true) ||
                tx.note.contains(q, ignoreCase = true) ||
                tx.currencyCode.contains(q, ignoreCase = true)
            matchesType && matchesCategory && matchesQuery
        }

        var goalsSavedBase = 0.0
        var goalsTargetBase = 0.0
        goals.forEach { goal ->
            goalsSavedBase += CurrencyCatalog.convert(goal.savedAmount, goal.currencyCode, baseCurrency.code, ratesMap)
            goalsTargetBase += CurrencyCatalog.convert(goal.targetAmount, goal.currencyCode, baseCurrency.code, ratesMap)
        }

        VaultUiState(
            isLoaded = true,
            baseCurrency = baseCurrency,
            calculatorCurrency = calcCurrency,
            converterFromCurrency = fromCurrency,
            converterToCurrency = toCurrency,
            currencies = activeCurrencies,
            ratesMap = ratesMap,
            lastRatesSyncMillis = prefs.lastSyncMillis,
            isSyncingRates = uiBundle.isSyncing,
            rateSyncMessage = uiBundle.syncMessage,
            allTransactions = transactions,
            filteredTransactions = filtered,
            searchQuery = uiBundle.query,
            filterType = uiBundle.type,
            selectedCategoryFilter = uiBundle.category,
            totalIncomeBase = incomeBase,
            totalExpenseBase = expenseBase,
            netBalanceBase = netBase,
            savingsMarginPercent = marginPct,
            topExpenseCategories = topCategories,
            goals = goals,
            totalGoalsSavedBase = goalsSavedBase,
            totalGoalsTargetBase = goalsTargetBase
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VaultUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: LedgerFilterType) {
        _filterType.value = type
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategoryFilter.value = if (_selectedCategoryFilter.value == category) null else category
    }

    fun setBaseCurrency(code: String) {
        viewModelScope.launch { repository.setBaseCurrency(code) }
    }

    fun setCalculatorCurrency(code: String) {
        viewModelScope.launch { repository.setCalculatorCurrency(code) }
    }

    fun setConverterPair(fromCode: String, toCode: String) {
        viewModelScope.launch { repository.setConverterPair(fromCode, toCode) }
    }

    fun saveTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.addOrUpdateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun saveGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.addOrUpdateGoal(goal)
        }
    }

    fun deleteGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    fun adjustGoalProgress(
        goal: SavingsGoalEntity,
        inputAmount: Double,
        inputCurrencyCode: String,
        isDeposit: Boolean,
        alsoLogInLedger: Boolean
    ) {
        if (inputAmount <= 0.0) return
        viewModelScope.launch {
            val rates = uiState.value.ratesMap
            val convertedToGoalCurrency = CurrencyCatalog.convert(
                amount = inputAmount,
                fromCode = inputCurrencyCode,
                toCode = goal.currencyCode,
                ratesMap = rates
            )
            val newSaved = if (isDeposit) {
                goal.savedAmount + convertedToGoalCurrency
            } else {
                (goal.savedAmount - convertedToGoalCurrency).coerceAtLeast(0.0)
            }
            repository.addOrUpdateGoal(goal.copy(savedAmount = newSaved))

            if (alsoLogInLedger) {
                repository.addOrUpdateTransaction(
                    TransactionEntity(
                        title = if (isDeposit) "Goal Deposit: ${goal.title}" else "Goal Withdraw: ${goal.title}",
                        amount = inputAmount,
                        type = if (isDeposit) TransactionType.EXPENSE.name else TransactionType.INCOME.name,
                        category = if (isDeposit) "Savings Transfer" else "Other Income",
                        currencyCode = inputCurrencyCode,
                        note = "Linked to savings goal: ${goal.title}"
                    )
                )
            }
        }
    }

    fun updateCurrencyRate(currency: CurrencyRateEntity, newRatePerUsd: Double) {
        if (newRatePerUsd <= 0.0) return
        viewModelScope.launch {
            repository.saveUpdatedCurrency(
                currency.copy(
                    ratePerUsd = newRatePerUsd,
                    isCustomRate = true,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleCurrencyPinned(currency: CurrencyRateEntity) {
        viewModelScope.launch {
            repository.saveUpdatedCurrency(
                currency.copy(isPinned = !currency.isPinned)
            )
        }
    }

    fun syncLiveCurrencyRates() {
        if (_isSyncingRates.value) return
        viewModelScope.launch {
            _isSyncingRates.value = true
            _rateSyncMessage.value = null
            val result = repository.syncLiveCurrencyRates()
            _isSyncingRates.value = false
            _rateSyncMessage.value = result.fold(
                onSuccess = { count -> "Updated $count world currencies & saved offline." },
                onFailure = { "Offline or unreachable — using saved local rates." }
            )
        }
    }

    fun resetAllCurrencyRates() {
        viewModelScope.launch {
            repository.resetAllRatesToDefault()
            _rateSyncMessage.value = "Restored default offline currency rates."
        }
    }

    fun clearRateSyncMessage() {
        _rateSyncMessage.value = null
    }
}
