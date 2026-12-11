package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CurrencyRateEntity
import com.example.domain.CurrencyCatalog
import com.example.ui.VaultUiState
import com.example.ui.components.CurrencyBadgePill
import com.example.ui.components.CurrencyPickerSheet
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MonoTextStyles
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CurrencyScreen(
    uiState: VaultUiState,
    onConverterPairChange: (String, String) -> Unit,
    onUpdateRate: (CurrencyRateEntity, Double) -> Unit,
    onTogglePinned: (CurrencyRateEntity) -> Unit,
    onSyncLiveRates: () -> Unit,
    onResetRates: () -> Unit,
    onDismissSyncMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var amountText by remember { mutableStateOf("100") }
    var searchQuery by remember { mutableStateOf("") }
    var pickingFrom by remember { mutableStateOf(false) }
    var pickingTo by remember { mutableStateOf(false) }
    var editingCurrency by remember { mutableStateOf<CurrencyRateEntity?>(null) }

    val fromCurrency = uiState.converterFromCurrency
    val toCurrency = uiState.converterToCurrency
    val inputAmount = amountText.toDoubleOrNull() ?: 0.0

    val convertedAmount = remember(inputAmount, fromCurrency, toCurrency, uiState.ratesMap) {
        CurrencyCatalog.convert(inputAmount, fromCurrency.code, toCurrency.code, uiState.ratesMap)
    }

    val oneUnitRate = remember(fromCurrency, toCurrency, uiState.ratesMap) {
        CurrencyCatalog.convert(1.0, fromCurrency.code, toCurrency.code, uiState.ratesMap)
    }

    val syncStatusText = remember(uiState.lastRatesSyncMillis) {
        val ms = uiState.lastRatesSyncMillis
        if (ms == null) {
            "Built-in offline rates • Tap update when online"
        } else {
            val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            "Cached offline • Last synced ${fmt.format(Date(ms))}"
        }
    }

    val filteredCurrencies = remember(uiState.currencies, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) uiState.currencies
        else uiState.currencies.filter {
            it.code.contains(q, ignoreCase = true) ||
                it.name.contains(q, ignoreCase = true) ||
                it.symbol.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = "Offline Market Cache",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "World Market Rates (${uiState.currencies.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = syncStatusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onSyncLiveRates,
                            enabled = !uiState.isSyncingRates,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("update_live_rates_btn")
                        ) {
                            if (uiState.isSyncingRates) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Fetching Rates...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Update All Country Rates")
                            }
                        }
                        OutlinedButton(
                            onClick = onResetRates,
                            enabled = !uiState.isSyncingRates,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_rates_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset default rates",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = uiState.rateSyncMessage != null) {
                        uiState.rateSyncMessage?.let { msg ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = onDismissSyncMessage,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "Currency Converter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "1 ${fromCurrency.code} = ${CurrencyCatalog.formatRate(oneUnitRate)} ${toCurrency.code}",
                            style = MonoTextStyles.RateValue,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount in ${fromCurrency.code} (${fromCurrency.symbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converter_amount_input")
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CurrencyBadgePill(
                            currency = fromCurrency,
                            onClick = { pickingFrom = true },
                            modifier = Modifier.testTag("converter_from_btn")
                        )
                        FilledTonalIconButton(
                            onClick = { onConverterPairChange(toCurrency.code, fromCurrency.code) },
                            modifier = Modifier.testTag("converter_swap_btn")
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap currencies")
                        }
                        CurrencyBadgePill(
                            currency = toCurrency,
                            onClick = { pickingTo = true },
                            modifier = Modifier.testTag("converter_to_btn")
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "CONVERTED AMOUNT (${toCurrency.name})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyCatalog.formatMoney(convertedAmount, toCurrency, includeCode = true),
                                style = MonoTextStyles.HeroAmount,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("converter_result_text")
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "All ${uiState.currencies.size} Currencies",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap any row to edit rate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filter currencies (USD, INR, JPY, Dirham...)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("currency_list_search")
                )
            }
        }

        items(filteredCurrencies, key = { it.code }) { currency ->
            val convertedForRow = CurrencyCatalog.convert(
                amount = inputAmount,
                fromCode = fromCurrency.code,
                toCode = currency.code,
                ratesMap = uiState.ratesMap
            )
            CurrencyRateRowCard(
                currency = currency,
                convertedAmount = convertedForRow,
                onEditRate = { editingCurrency = currency },
                onTogglePin = { onTogglePinned(currency) }
            )
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (pickingFrom) {
        CurrencyPickerSheet(
            title = "Convert From",
            currencies = uiState.currencies,
            selectedCode = fromCurrency.code,
            onSelect = { onConverterPairChange(it.code, toCurrency.code) },
            onDismiss = { pickingFrom = false }
        )
    }

    if (pickingTo) {
        CurrencyPickerSheet(
            title = "Convert To",
            currencies = uiState.currencies,
            selectedCode = toCurrency.code,
            onSelect = { onConverterPairChange(fromCurrency.code, it.code) },
            onDismiss = { pickingTo = false }
        )
    }

    editingCurrency?.let { target ->
        EditOfflineRateDialog(
            currency = target,
            onConfirm = { newRate ->
                onUpdateRate(target, newRate)
                editingCurrency = null
            },
            onDismiss = { editingCurrency = null }
        )
    }
}

@Composable
private fun CurrencyRateRowCard(
    currency: CurrencyRateEntity,
    convertedAmount: Double,
    onEditRate: () -> Unit,
    onTogglePin: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onEditRate)
            .testTag("currency_row_${currency.code}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(text = currency.flagEmoji, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currency.code,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (currency.isCustomRate) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Custom",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = currency.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyCatalog.formatMoney(convertedAmount, currency),
                    style = MonoTextStyles.ListAmount,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "1$ = ${CurrencyCatalog.formatRate(currency.ratePerUsd)}",
                        style = MonoTextStyles.RateValue,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit rate",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = if (currency.isPinned) "Unpin currency" else "Pin currency",
                    tint = if (currency.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EditOfflineRateDialog(
    currency: CurrencyRateEntity,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var rateText by remember { mutableStateOf(currency.ratePerUsd.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Offline Rate (${currency.code})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Set how many ${currency.name} (${currency.symbol}) equal 1.00 US Dollar (USD) for offline calculations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("1 USD = ? ${currency.code}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = currency.code != "USD",
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_rate_input")
                )
                if (currency.code == "USD") {
                    Text(
                        text = "USD is the internal anchor currency (1.00).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = rateText.toDoubleOrNull()
                    if (parsed != null && parsed > 0.0) {
                        onConfirm(parsed)
                    }
                },
                enabled = currency.code != "USD" && (rateText.toDoubleOrNull() ?: 0.0) > 0.0,
                modifier = Modifier.testTag("edit_rate_save_btn")
            ) {
                Text("Save Rate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
