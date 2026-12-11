package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vault_preferences")

class PreferencesManager(private val context: Context) {

    companion object {
        private val BASE_CURRENCY_KEY = stringPreferencesKey("base_currency")
        private val CONVERTER_FROM_KEY = stringPreferencesKey("converter_from")
        private val CONVERTER_TO_KEY = stringPreferencesKey("converter_to")
        private val CALC_CURRENCY_KEY = stringPreferencesKey("calc_currency")
        private val LAST_RATES_SYNC_KEY = longPreferencesKey("last_rates_sync_millis")
    }

    val baseCurrencyCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[BASE_CURRENCY_KEY] ?: "USD"
    }

    val converterFromCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[CONVERTER_FROM_KEY] ?: "USD"
    }

    val converterToCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[CONVERTER_TO_KEY] ?: "EUR"
    }

    val calculatorCurrencyCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[CALC_CURRENCY_KEY] ?: "USD"
    }

    val lastRatesSyncMillis: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[LAST_RATES_SYNC_KEY]
    }

    suspend fun setBaseCurrency(code: String) {
        context.dataStore.edit { prefs ->
            prefs[BASE_CURRENCY_KEY] = code
        }
    }

    suspend fun setConverterPair(fromCode: String, toCode: String) {
        context.dataStore.edit { prefs ->
            prefs[CONVERTER_FROM_KEY] = fromCode
            prefs[CONVERTER_TO_KEY] = toCode
        }
    }

    suspend fun setCalculatorCurrency(code: String) {
        context.dataStore.edit { prefs ->
            prefs[CALC_CURRENCY_KEY] = code
        }
    }

    suspend fun setLastRatesSyncMillis(timestamp: Long?) {
        context.dataStore.edit { prefs ->
            if (timestamp == null) {
                prefs.remove(LAST_RATES_SYNC_KEY)
            } else {
                prefs[LAST_RATES_SYNC_KEY] = timestamp
            }
        }
    }
}
