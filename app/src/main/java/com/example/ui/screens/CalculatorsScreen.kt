package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.VaultUiState
import com.example.ui.components.CurrencyBadgePill
import com.example.ui.components.CurrencyPickerSheet

enum class CalculatorTool(val title: String, val icon: ImageVector) {
    MARGIN("Margin & Markup", Icons.Rounded.TrendingUp),
    COMPOUND("Compound Growth", Icons.Rounded.ShowChart),
    LOAN("Loan & EMI", Icons.Rounded.AccountBalance),
    ROI("ROI & CAGR", Icons.Rounded.Calculate),
    DISCOUNT_SPLIT("Tax, Tip & Split", Icons.Rounded.ReceiptLong),
    BUDGET("50/30/20 Budget", Icons.Rounded.PieChart)
}

@Composable
fun CalculatorsScreen(
    uiState: VaultUiState,
    onCalculatorCurrencyChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTool by remember { mutableStateOf(CalculatorTool.MARGIN) }
    var showCurrencyPicker by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Money Calculators",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Offline precision in ${uiState.calculatorCurrency.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CurrencyBadgePill(
                        currency = uiState.calculatorCurrency,
                        onClick = { showCurrencyPicker = true },
                        modifier = Modifier.testTag("calc_currency_btn")
                    )
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                CalculatorTool.entries.forEach { tool ->
                    FilterChip(
                        selected = selectedTool == tool,
                        onClick = { selectedTool = tool },
                        leadingIcon = {
                            Icon(imageVector = tool.icon, contentDescription = null)
                        },
                        label = { Text(tool.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("calc_tab_${tool.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    when (selectedTool) {
                        CalculatorTool.MARGIN -> MarginCalculatorCard(
                            currency = uiState.calculatorCurrency,
                            baseCurrency = uiState.baseCurrency,
                            ratesMap = uiState.ratesMap
                        )
                        CalculatorTool.COMPOUND -> CompoundCalculatorCard(uiState.calculatorCurrency)
                        CalculatorTool.LOAN -> LoanCalculatorCard(uiState.calculatorCurrency)
                        CalculatorTool.ROI -> RoiCalculatorCard(uiState.calculatorCurrency)
                        CalculatorTool.DISCOUNT_SPLIT -> DiscountTaxSplitCard(uiState.calculatorCurrency)
                        CalculatorTool.BUDGET -> BudgetAllocatorCard(uiState.calculatorCurrency)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showCurrencyPicker) {
        CurrencyPickerSheet(
            title = "Calculator Currency",
            currencies = uiState.currencies,
            selectedCode = uiState.calculatorCurrency.code,
            onSelect = { onCalculatorCurrencyChange(it.code) },
            onDismiss = { showCurrencyPicker = false }
        )
    }
}
