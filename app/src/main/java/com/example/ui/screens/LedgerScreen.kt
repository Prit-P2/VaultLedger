package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CurrencyRateEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.domain.CategoryCatalog
import com.example.domain.CurrencyCatalog
import com.example.ui.LedgerFilterType
import com.example.ui.VaultUiState
import com.example.ui.components.CurrencyBadgePill
import com.example.ui.components.CurrencyPickerSheet
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.MintSoft
import com.example.ui.theme.MonoTextStyles
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LedgerScreen(
    uiState: VaultUiState,
    onBaseCurrencyChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterTypeChange: (LedgerFilterType) -> Unit,
    onCategoryFilterToggle: (String?) -> Unit,
    onSaveTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    showAddSheet: Boolean,
    onOpenAddSheet: () -> Unit,
    onCloseAddSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showBaseCurrencyPicker by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            HeroBalanceCard(
                uiState = uiState,
                onPickBaseCurrency = { showBaseCurrencyPicker = true }
            )
        }

        if (uiState.topExpenseCategories.isNotEmpty()) {
            item {
                CategoryBreakdownCard(
                    uiState = uiState,
                    onCategoryClick = onCategoryFilterToggle
                )
            }
        }

        item {
            LedgerSearchAndFilters(
                uiState = uiState,
                onSearchQueryChange = onSearchQueryChange,
                onFilterTypeChange = onFilterTypeChange,
                onClearCategory = { onCategoryFilterToggle(null) }
            )
        }

        if (uiState.filteredTransactions.isEmpty()) {
            item {
                EmptyLedgerCard(
                    hasAnyTransactions = uiState.allTransactions.isNotEmpty(),
                    onAddClick = onOpenAddSheet
                )
            }
        } else {
            items(uiState.filteredTransactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    transaction = tx,
                    baseCurrency = uiState.baseCurrency,
                    ratesMap = uiState.ratesMap,
                    onClick = { editingTransaction = tx }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }

    if (showBaseCurrencyPicker) {
        CurrencyPickerSheet(
            title = "Primary Display Currency",
            currencies = uiState.currencies,
            selectedCode = uiState.baseCurrency.code,
            onSelect = { onBaseCurrencyChange(it.code) },
            onDismiss = { showBaseCurrencyPicker = false }
        )
    }

    if (showAddSheet || editingTransaction != null) {
        TransactionEditorSheet(
            initialTransaction = editingTransaction,
            defaultCurrency = uiState.baseCurrency,
            currencies = uiState.currencies,
            ratesMap = uiState.ratesMap,
            onSave = {
                onSaveTransaction(it)
                editingTransaction = null
                onCloseAddSheet()
            },
            onDelete = {
                onDeleteTransaction(it)
                editingTransaction = null
                onCloseAddSheet()
            },
            onDismiss = {
                editingTransaction = null
                onCloseAddSheet()
            }
        )
    }
}

@Composable
private fun HeroBalanceCard(
    uiState: VaultUiState,
    onPickBaseCurrency: () -> Unit
) {
    val base = uiState.baseCurrency
    Card(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            EmeraldDeep,
                            Color(0xFF104F3C),
                            Color(0xFF0A3226)
                        )
                    )
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_vault_banner_1797016848962),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.24f)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "Offline Vault",
                            tint = MintSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NET BALANCE (${base.code})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MintSoft.copy(alpha = 0.9f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    CurrencyBadgePill(
                        currency = base,
                        onClick = onPickBaseCurrency,
                        darkSurface = true,
                        modifier = Modifier.testTag("ledger_base_currency_btn")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = CurrencyCatalog.formatMoney(uiState.netBalanceBase, base),
                    style = MonoTextStyles.HeroAmount,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("hero_net_balance")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HeroSubMetric(
                        label = "Income",
                        value = CurrencyCatalog.formatCompactMoney(uiState.totalIncomeBase, base),
                        icon = Icons.Rounded.ArrowDownward,
                        accent = MintSoft,
                        modifier = Modifier.weight(1f)
                    )
                    HeroSubMetric(
                        label = "Expenses",
                        value = CurrencyCatalog.formatCompactMoney(uiState.totalExpenseBase, base),
                        icon = Icons.Rounded.ArrowUpward,
                        accent = Color(0xFFFCA5A5),
                        modifier = Modifier.weight(1f)
                    )
                    HeroSubMetric(
                        label = "Margin",
                        value = String.format(Locale.US, "%.1f%%", uiState.savingsMarginPercent),
                        icon = null,
                        accent = GoldBright,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSubMetric(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Black.copy(alpha = 0.25f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MonoTextStyles.ListAmount,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    uiState: VaultUiState,
    onCategoryClick: (String?) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Top Expense Breakdown",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            uiState.topExpenseCategories.forEach { summary ->
                val isSelected = uiState.selectedCategoryFilter == summary.category
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCategoryClick(summary.category) }
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            else Color.Transparent
                        )
                        .padding(vertical = 5.dp, horizontal = 4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = summary.category,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${CurrencyCatalog.formatMoney(summary.amountBase, uiState.baseCurrency)} (${String.format(Locale.US, "%.0f%%", summary.sharePercent)})",
                            style = MonoTextStyles.RateValue,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (summary.sharePercent / 100f).coerceIn(0f, 1f) },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerSearchAndFilters(
    uiState: VaultUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterTypeChange: (LedgerFilterType) -> Unit,
    onClearCategory: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search transactions, notes, currencies...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ledger_search_input")
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            LedgerFilterType.entries.forEach { filter ->
                val selected = uiState.filterType == filter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterTypeChange(filter) },
                    label = {
                        Text(
                            when (filter) {
                                LedgerFilterType.ALL -> "All"
                                LedgerFilterType.INCOME -> "Income"
                                LedgerFilterType.EXPENSE -> "Expenses"
                            }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
                )
            }
            if (uiState.selectedCategoryFilter != null) {
                FilterChip(
                    selected = true,
                    onClick = onClearCategory,
                    label = { Text(uiState.selectedCategoryFilter) },
                    trailingIcon = {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear category filter",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun TransactionRowCard(
    transaction: TransactionEntity,
    baseCurrency: CurrencyRateEntity,
    ratesMap: Map<String, CurrencyRateEntity>,
    onClick: () -> Unit
) {
    val isIncome = transaction.type == TransactionType.INCOME.name
    val txCurrency = CurrencyCatalog.getCurrency(transaction.currencyCode, ratesMap)
    val convertedBase = CurrencyCatalog.convert(
        amount = transaction.amount,
        fromCode = txCurrency.code,
        toCode = baseCurrency.code,
        ratesMap = ratesMap
    )
    val dateText = remember(transaction.timestamp) {
        SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(transaction.timestamp))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("transaction_item_${transaction.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isIncome) IncomeGreen.copy(alpha = 0.14f)
                        else ExpenseCoral.copy(alpha = 0.12f)
                    )
            ) {
                Icon(
                    imageVector = CategoryCatalog.iconForTransactionCategory(transaction.category),
                    contentDescription = transaction.category,
                    tint = if (isIncome) IncomeGreen else ExpenseCoral,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${transaction.category} • $dateText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (transaction.note.isNotBlank()) {
                    Text(
                        text = transaction.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                val signedAmount = if (isIncome) transaction.amount else -transaction.amount
                Text(
                    text = CurrencyCatalog.formatMoney(signedAmount, txCurrency, showSign = true),
                    style = MonoTextStyles.ListAmount,
                    color = if (isIncome) IncomeGreen else ExpenseCoral
                )
                if (txCurrency.code != baseCurrency.code) {
                    Text(
                        text = "≈ ${CurrencyCatalog.formatMoney(if (isIncome) convertedBase else -convertedBase, baseCurrency, showSign = true)}",
                        style = MonoTextStyles.RateValue,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLedgerCard(
    hasAnyTransactions: Boolean,
    onAddClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = if (hasAnyTransactions) "No Matching Transactions" else "Your Offline Ledger is Ready",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasAnyTransactions)
                    "Try clearing your search or category filter."
                else
                    "Record income or expenses in any currency. Everything stays 100% private and offline on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!hasAnyTransactions) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAddClick,
                    modifier = Modifier.testTag("empty_add_transaction_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Record First Transaction")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TransactionEditorSheet(
    initialTransaction: TransactionEntity?,
    defaultCurrency: CurrencyRateEntity,
    currencies: List<CurrencyRateEntity>,
    ratesMap: Map<String, CurrencyRateEntity>,
    onSave: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var txType by remember {
        mutableStateOf(
            if (initialTransaction?.type == TransactionType.INCOME.name) TransactionType.INCOME
            else TransactionType.EXPENSE
        )
    }
    var amountText by remember {
        mutableStateOf(
            initialTransaction?.amount?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var selectedCurrencyCode by remember {
        mutableStateOf(initialTransaction?.currencyCode ?: defaultCurrency.code)
    }
    var titleText by remember { mutableStateOf(initialTransaction?.title ?: "") }
    var noteText by remember { mutableStateOf(initialTransaction?.note ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            initialTransaction?.category ?: if (txType == TransactionType.INCOME) "Salary" else "Food & Dining"
        )
    }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val categories = if (txType == TransactionType.INCOME) {
        CategoryCatalog.incomeCategories
    } else {
        CategoryCatalog.expenseCategories
    }

    val selectedCurrency = CurrencyCatalog.getCurrency(selectedCurrencyCode, ratesMap)
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = if (initialTransaction == null) "Record Transaction" else "Edit Transaction",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = txType == TransactionType.EXPENSE,
                    onClick = {
                        txType = TransactionType.EXPENSE
                        if (CategoryCatalog.expenseCategories.none { it.name == selectedCategory }) {
                            selectedCategory = "Food & Dining"
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tx_type_expense")
                ) {
                    Text("Expense")
                }
                SegmentedButton(
                    selected = txType == TransactionType.INCOME,
                    onClick = {
                        txType = TransactionType.INCOME
                        if (CategoryCatalog.incomeCategories.none { it.name == selectedCategory }) {
                            selectedCategory = "Salary"
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tx_type_income")
                ) {
                    Text("Income")
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        amountError = false
                    },
                    label = { Text("Amount (${selectedCurrency.symbol})") },
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tx_amount_input")
                )
                CurrencyBadgePill(
                    currency = selectedCurrency,
                    onClick = { showCurrencyPicker = true },
                    modifier = Modifier.testTag("tx_currency_picker_btn")
                )
            }

            AnimatedVisibility(visible = parsedAmount > 0.0 && selectedCurrency.code != defaultCurrency.code) {
                val baseVal = CurrencyCatalog.convert(parsedAmount, selectedCurrency.code, defaultCurrency.code, ratesMap)
                Text(
                    text = "Converted to base: ${CurrencyCatalog.formatMoney(baseVal, defaultCurrency, includeCode = true)}",
                    style = MonoTextStyles.RateValue,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Title (e.g. Client Invoice, Groceries)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_title_input")
            )

            Text(
                text = "Category",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.name,
                        onClick = { selectedCategory = cat.name },
                        leadingIcon = {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(cat.name) }
                    )
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Note (optional)") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (initialTransaction != null) {
                    OutlinedButton(
                        onClick = { onDelete(initialTransaction) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.testTag("tx_delete_btn")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
                Button(
                    onClick = {
                        val validAmt = amountText.toDoubleOrNull()
                        if (validAmt == null || validAmt <= 0.0) {
                            amountError = true
                            return@Button
                        }
                        val finalTitle = titleText.trim().ifEmpty { selectedCategory }
                        onSave(
                            TransactionEntity(
                                id = initialTransaction?.id ?: 0L,
                                title = finalTitle,
                                amount = validAmt,
                                type = txType.name,
                                category = selectedCategory,
                                currencyCode = selectedCurrency.code,
                                note = noteText.trim(),
                                timestamp = initialTransaction?.timestamp ?: System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("tx_save_btn")
                ) {
                    Text(if (initialTransaction == null) "Save Transaction" else "Update")
                }
            }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerSheet(
            title = "Transaction Currency",
            currencies = currencies,
            selectedCode = selectedCurrency.code,
            onSelect = { selectedCurrencyCode = it.code },
            onDismiss = { showCurrencyPicker = false }
        )
    }
}
