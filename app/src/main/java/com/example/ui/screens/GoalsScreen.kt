package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CurrencyRateEntity
import com.example.data.local.SavingsGoalEntity
import com.example.domain.CategoryCatalog
import com.example.domain.CurrencyCatalog
import com.example.ui.VaultUiState
import com.example.ui.components.CurrencyBadgePill
import com.example.ui.components.CurrencyPickerSheet
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.MonoTextStyles
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

@Composable
fun GoalsScreen(
    uiState: VaultUiState,
    onSaveGoal: (SavingsGoalEntity) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    onAdjustGoalProgress: (SavingsGoalEntity, Double, String, Boolean, Boolean) -> Unit,
    showAddSheet: Boolean,
    onOpenAddSheet: () -> Unit,
    onCloseAddSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var adjustTargetGoal by remember { mutableStateOf<Pair<SavingsGoalEntity, Boolean>?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            GoalsOverviewCard(uiState = uiState)
        }

        if (uiState.goals.isEmpty()) {
            item {
                EmptyGoalsCard(onCreateGoal = onOpenAddSheet)
            }
        } else {
            items(uiState.goals, key = { it.id }) { goal ->
                GoalItemCard(
                    goal = goal,
                    baseCurrency = uiState.baseCurrency,
                    ratesMap = uiState.ratesMap,
                    onDeposit = { adjustTargetGoal = goal to true },
                    onWithdraw = { adjustTargetGoal = goal to false },
                    onEdit = { editingGoal = goal }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }

    if (showAddSheet || editingGoal != null) {
        GoalEditorSheet(
            initialGoal = editingGoal,
            defaultCurrency = uiState.baseCurrency,
            currencies = uiState.currencies,
            ratesMap = uiState.ratesMap,
            onSave = {
                onSaveGoal(it)
                editingGoal = null
                onCloseAddSheet()
            },
            onDelete = {
                onDeleteGoal(it)
                editingGoal = null
                onCloseAddSheet()
            },
            onDismiss = {
                editingGoal = null
                onCloseAddSheet()
            }
        )
    }

    adjustTargetGoal?.let { (goal, isDeposit) ->
        GoalContributionDialog(
            goal = goal,
            isDeposit = isDeposit,
            defaultCurrency = uiState.baseCurrency,
            currencies = uiState.currencies,
            ratesMap = uiState.ratesMap,
            onConfirm = { amount, code, logInLedger ->
                onAdjustGoalProgress(goal, amount, code, isDeposit, logInLedger)
                adjustTargetGoal = null
            },
            onDismiss = { adjustTargetGoal = null }
        )
    }
}

@Composable
private fun GoalsOverviewCard(uiState: VaultUiState) {
    val base = uiState.baseCurrency
    val overallProgress = if (uiState.totalGoalsTargetBase > 0.0) {
        (uiState.totalGoalsSavedBase / uiState.totalGoalsTargetBase).toFloat().coerceIn(0f, 1f)
    } else 0f

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOTAL SAVINGS VAULT (${base.code})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyCatalog.formatMoney(uiState.totalGoalsSavedBase, base),
                        style = MonoTextStyles.HeroAmount,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "${(overallProgress * 100).toInt()}%",
                        style = MonoTextStyles.CardAmount,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { overallProgress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (uiState.goals.isEmpty())
                    "Set targets to grow your reserves with clear milestones"
                else
                    "${uiState.goals.size} active goal(s) • Target total ${CurrencyCatalog.formatMoney(uiState.totalGoalsTargetBase, base)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun GoalItemCard(
    goal: SavingsGoalEntity,
    baseCurrency: CurrencyRateEntity,
    ratesMap: Map<String, CurrencyRateEntity>,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onEdit: () -> Unit
) {
    val goalCurrency = CurrencyCatalog.getCurrency(goal.currencyCode, ratesMap)
    val progress = if (goal.targetAmount > 0.0) {
        (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    } else 0f
    val pct = if (goal.targetAmount > 0.0) ((goal.savedAmount / goal.targetAmount) * 100.0) else 0.0
    val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)
    val isReached = goal.savedAmount >= goal.targetAmount && goal.targetAmount > 0.0

    val targetDateInfo = remember(goal.targetDateMillis, remaining) {
        goal.targetDateMillis?.let { targetMs ->
            val now = System.currentTimeMillis()
            val daysLeft = TimeUnit.MILLISECONDS.toDays(targetMs - now).coerceAtLeast(1L)
            val monthsLeft = ceil(daysLeft / 30.0).coerceAtLeast(1.0)
            val perMonth = remaining / monthsLeft
            val dateStr = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(targetMs))
            Triple(dateStr, daysLeft, perMonth)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onEdit)
            .testTag("goal_card_${goal.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (isReached) IncomeGreen.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.primaryContainer
                        )
                ) {
                    Icon(
                        imageVector = if (isReached) Icons.Rounded.CheckCircle else CategoryCatalog.iconForGoalCategory(goal.category),
                        contentDescription = goal.category,
                        tint = if (isReached) IncomeGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${goal.category} • ${goalCurrency.code}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (isReached) IncomeGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = if (isReached) IncomeGreen else GoldAccent,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isReached) "Achieved!" else String.format(Locale.US, "%.1f%%", pct),
                        style = MonoTextStyles.RateValue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Saved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyCatalog.formatMoney(goal.savedAmount, goalCurrency),
                        style = MonoTextStyles.CardAmount,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Target",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyCatalog.formatMoney(goal.targetAmount, goalCurrency),
                        style = MonoTextStyles.ListAmount
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                color = if (isReached) IncomeGreen else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (goalCurrency.code != baseCurrency.code) {
                val savedBase = CurrencyCatalog.convert(goal.savedAmount, goalCurrency.code, baseCurrency.code, ratesMap)
                val targetBase = CurrencyCatalog.convert(goal.targetAmount, goalCurrency.code, baseCurrency.code, ratesMap)
                Text(
                    text = "In ${baseCurrency.code}: ${CurrencyCatalog.formatMoney(savedBase, baseCurrency)} / ${CurrencyCatalog.formatMoney(targetBase, baseCurrency)}",
                    style = MonoTextStyles.RateValue,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (!isReached) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${CurrencyCatalog.formatMoney(remaining, goalCurrency)} left",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (targetDateInfo != null) {
                        val (dateStr, _, perMonth) = targetDateInfo
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$dateStr • ${CurrencyCatalog.formatCompactMoney(perMonth, goalCurrency)}/mo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onWithdraw,
                    enabled = goal.savedAmount > 0.0,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_withdraw_btn_${goal.id}")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Withdraw")
                }
                Button(
                    onClick = onDeposit,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("goal_deposit_btn_${goal.id}")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Money")
                }
            }
        }
    }
}

@Composable
private fun EmptyGoalsCard(onCreateGoal: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_goals_illustration_1797016849436),
                contentDescription = "Savings Goal Illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Set Your First Savings Goal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Define an amount in any currency, track your pace, and celebrate hitting 100% — completely offline.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onCreateGoal,
                modifier = Modifier.testTag("empty_create_goal_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Savings Goal")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GoalEditorSheet(
    initialGoal: SavingsGoalEntity?,
    defaultCurrency: CurrencyRateEntity,
    currencies: List<CurrencyRateEntity>,
    ratesMap: Map<String, CurrencyRateEntity>,
    onSave: (SavingsGoalEntity) -> Unit,
    onDelete: (SavingsGoalEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(initialGoal?.title ?: "") }
    var targetText by remember {
        mutableStateOf(
            initialGoal?.targetAmount?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var savedText by remember {
        mutableStateOf(
            initialGoal?.savedAmount?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: "0"
        )
    }
    var currencyCode by remember { mutableStateOf(initialGoal?.currencyCode ?: defaultCurrency.code) }
    var selectedCategory by remember { mutableStateOf(initialGoal?.category ?: "Emergency Fund") }
    var targetMonthsPreset by remember { mutableStateOf<Int?>(null) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }

    val selectedCurrency = CurrencyCatalog.getCurrency(currencyCode, ratesMap)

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
                text = if (initialGoal == null) "New Savings Goal" else "Edit Savings Goal",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; hasError = false },
                label = { Text("Goal Name (e.g. Emergency Reserve, Japan Trip)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        targetText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        hasError = false
                    },
                    label = { Text("Target Amount (${selectedCurrency.symbol})") },
                    isError = hasError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_target_input")
                )
                CurrencyBadgePill(
                    currency = selectedCurrency,
                    onClick = { showCurrencyPicker = true }
                )
            }

            OutlinedTextField(
                value = savedText,
                onValueChange = { savedText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Initial / Current Saved (${selectedCurrency.symbol})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Target Horizon (Optional)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3 to "3M", 6 to "6M", 12 to "1Y", 24 to "2Y", 60 to "5Y").forEach { (months, label) ->
                    FilterChip(
                        selected = targetMonthsPreset == months,
                        onClick = { targetMonthsPreset = if (targetMonthsPreset == months) null else months },
                        label = { Text(label) }
                    )
                }
            }

            Text(
                text = "Goal Category",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CategoryCatalog.goalCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.name,
                        onClick = { selectedCategory = cat.name },
                        leadingIcon = {
                            Icon(cat.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(cat.name) }
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (initialGoal != null) {
                    OutlinedButton(
                        onClick = { onDelete(initialGoal) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
                Button(
                    onClick = {
                        val target = targetText.toDoubleOrNull()
                        if (target == null || target <= 0.0) {
                            hasError = true
                            return@Button
                        }
                        val saved = (savedText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                        val targetDateMillis = targetMonthsPreset?.let { months ->
                            System.currentTimeMillis() + TimeUnit.DAYS.toMillis(months * 30L)
                        } ?: initialGoal?.targetDateMillis

                        onSave(
                            SavingsGoalEntity(
                                id = initialGoal?.id ?: 0L,
                                title = title.trim().ifEmpty { selectedCategory },
                                targetAmount = target,
                                savedAmount = saved,
                                currencyCode = selectedCurrency.code,
                                category = selectedCategory,
                                targetDateMillis = targetDateMillis,
                                createdAtMillis = initialGoal?.createdAtMillis ?: System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("goal_save_btn")
                ) {
                    Text(if (initialGoal == null) "Create Goal" else "Update Goal")
                }
            }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerSheet(
            title = "Goal Currency",
            currencies = currencies,
            selectedCode = selectedCurrency.code,
            onSelect = { currencyCode = it.code },
            onDismiss = { showCurrencyPicker = false }
        )
    }
}

@Composable
private fun GoalContributionDialog(
    goal: SavingsGoalEntity,
    isDeposit: Boolean,
    defaultCurrency: CurrencyRateEntity,
    currencies: List<CurrencyRateEntity>,
    ratesMap: Map<String, CurrencyRateEntity>,
    onConfirm: (Double, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var selectedCode by remember { mutableStateOf(goal.currencyCode) }
    var alsoLogInLedger by remember { mutableStateOf(true) }
    var showPicker by remember { mutableStateOf(false) }

    val selectedCurrency = CurrencyCatalog.getCurrency(selectedCode, ratesMap)
    val goalCurrency = CurrencyCatalog.getCurrency(goal.currencyCode, ratesMap)
    val parsed = amountText.toDoubleOrNull() ?: 0.0
    val convertedToGoal = CurrencyCatalog.convert(parsed, selectedCode, goal.currencyCode, ratesMap)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isDeposit) "Add Money to ${goal.title}" else "Withdraw from ${goal.title}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount (${selectedCurrency.symbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("goal_adjust_amount_input")
                    )
                    CurrencyBadgePill(
                        currency = selectedCurrency,
                        onClick = { showPicker = true }
                    )
                }

                if (parsed > 0.0 && selectedCode != goal.currencyCode) {
                    Text(
                        text = "Converted to goal (${goalCurrency.code}): ${CurrencyCatalog.formatMoney(convertedToGoal, goalCurrency)}",
                        style = MonoTextStyles.RateValue,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { alsoLogInLedger = !alsoLogInLedger }
                ) {
                    Checkbox(
                        checked = alsoLogInLedger,
                        onCheckedChange = { alsoLogInLedger = it }
                    )
                    Text(
                        text = "Also record in Ledger transactions",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        onConfirm(amt, selectedCode, alsoLogInLedger)
                    }
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0,
                modifier = Modifier.testTag("goal_adjust_confirm_btn")
            ) {
                Text(if (isDeposit) "Deposit" else "Withdraw")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showPicker) {
        CurrencyPickerSheet(
            title = "Contribution Currency",
            currencies = currencies,
            selectedCode = selectedCode,
            onSelect = { selectedCode = it.code },
            onDismiss = { showPicker = false }
        )
    }
}
