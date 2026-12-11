package com.example.data.local

import com.example.data.remote.ExchangeRateSyncService
import com.example.domain.CurrencyCatalog
import kotlinx.coroutines.flow.Flow
import java.util.Currency
import java.util.Locale

class VaultRepository(
    private val dao: VaultDao,
    private val preferences: PreferencesManager
) {
    val transactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()
    val goals: Flow<List<SavingsGoalEntity>> = dao.getAllGoals()
    val currencies: Flow<List<CurrencyRateEntity>> = dao.getAllCurrencies()

    val baseCurrencyCode: Flow<String> = preferences.baseCurrencyCode
    val converterFromCode: Flow<String> = preferences.converterFromCode
    val converterToCode: Flow<String> = preferences.converterToCode
    val calculatorCurrencyCode: Flow<String> = preferences.calculatorCurrencyCode
    val lastRatesSyncMillis: Flow<Long?> = preferences.lastRatesSyncMillis

    suspend fun ensureCurrenciesSeeded() {
        if (dao.getCurrencyCount() == 0) {
            dao.insertCurrenciesIfAbsent(CurrencyCatalog.defaultCurrencies)
        } else {
            dao.insertCurrenciesIfAbsent(CurrencyCatalog.defaultCurrencies)
        }
    }

    suspend fun addOrUpdateTransaction(transaction: TransactionEntity) {
        if (transaction.id == 0L) {
            dao.insertTransaction(transaction)
        } else {
            dao.updateTransaction(transaction)
        }
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        dao.deleteTransaction(transaction)
    }

    suspend fun addOrUpdateGoal(goal: SavingsGoalEntity) {
        if (goal.id == 0L) {
            dao.insertGoal(goal)
        } else {
            dao.updateGoal(goal)
        }
    }

    suspend fun deleteGoal(goal: SavingsGoalEntity) {
        dao.deleteGoal(goal)
    }

    suspend fun saveUpdatedCurrency(currency: CurrencyRateEntity) {
        dao.updateCurrency(currency)
    }

    suspend fun syncLiveCurrencyRates(): Result<Int> {
        val remoteResult = ExchangeRateSyncService.fetchLatestUsdRates()
        return remoteResult.map { response ->
            val now = System.currentTimeMillis()
            val existingByCode = dao.getAllCurrenciesOnce().associateBy { it.code }
            val defaultsByCode = CurrencyCatalog.defaultCurrencies.associateBy { it.code }
            val updatedList = mutableListOf<CurrencyRateEntity>()

            for ((code, rate) in response.ratesPerUsd) {
                val existing = existingByCode[code] ?: defaultsByCode[code]
                if (existing != null) {
                    updatedList.add(
                        existing.copy(
                            ratePerUsd = rate,
                            isCustomRate = false,
                            updatedAtMillis = now
                        )
                    )
                } else {
                    // Add additional world currencies returned by the international FX feed
                    val isoCurrency = runCatching { Currency.getInstance(code) }.getOrNull()
                    if (isoCurrency != null) {
                        val displayName = isoCurrency.getDisplayName(Locale.US).ifBlank { code }
                        val symbol = isoCurrency.getSymbol(Locale.US).ifBlank { code }
                        val decimals = isoCurrency.defaultFractionDigits.coerceIn(0, 3)
                        updatedList.add(
                            CurrencyRateEntity(
                                code = code,
                                name = displayName,
                                symbol = symbol,
                                flagEmoji = flagFromCurrencyCode(code),
                                decimalPlaces = decimals,
                                ratePerUsd = rate,
                                isPinned = false,
                                isCustomRate = false,
                                updatedAtMillis = now
                            )
                        )
                    }
                }
            }

            if (updatedList.isNotEmpty()) {
                dao.upsertCurrencies(updatedList)
                preferences.setLastRatesSyncMillis(now)
            }
            updatedList.size
        }
    }

    suspend fun resetAllRatesToDefault() {
        dao.clearCurrencies()
        dao.upsertCurrencies(CurrencyCatalog.defaultCurrencies)
        preferences.setLastRatesSyncMillis(null)
    }

    suspend fun setBaseCurrency(code: String) = preferences.setBaseCurrency(code)

    suspend fun setConverterPair(fromCode: String, toCode: String) =
        preferences.setConverterPair(fromCode, toCode)

    suspend fun setCalculatorCurrency(code: String) = preferences.setCalculatorCurrency(code)

    private fun flagFromCurrencyCode(code: String): String {
        if (code.length < 2) return "🏳️"
        val country = code.take(2)
        if (!country.all { it in 'A'..'Z' }) return "🌐"
        val first = Character.codePointAt(country, 0) - 'A'.code + 0x1F1E6
        val second = Character.codePointAt(country, 1) - 'A'.code + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }
}
