package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CurrencyRateEntity
import com.example.domain.CurrencyCatalog
import com.example.domain.FinancialCalculators
import com.example.ui.components.MetricStatPill
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.MonoTextStyles
import java.util.Locale
import kotlin.math.ceil

@Composable
fun MarginCalculatorCard(
    currency: CurrencyRateEntity,
    baseCurrency: CurrencyRateEntity,
    ratesMap: Map<String, CurrencyRateEntity>
) {
    var reverseMode by remember { mutableStateOf(false) }
    var costText by remember { mutableStateOf("60") }
    var secondInputText by remember { mutableStateOf("100") } // Selling price or Target Margin %
    var fixedCostsText by remember { mutableStateOf("") }

    val cost = costText.toDoubleOrNull() ?: 0.0
    val secondVal = secondInputText.toDoubleOrNull() ?: 0.0
    val fixedCosts = fixedCostsText.toDoubleOrNull() ?: 0.0

    val result = remember(reverseMode, cost, secondVal, fixedCosts) {
        if (reverseMode) {
            FinancialCalculators.calculateSellingPriceForTargetMargin(cost, secondVal, fixedCosts)
        } else {
            FinancialCalculators.calculateMarginFromPrices(cost, secondVal, fixedCosts)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !reverseMode,
                onClick = {
                    reverseMode = false
                    secondInputText = "100"
                },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                modifier = Modifier.testTag("margin_mode_price")
            ) {
                Text("Cost & Price")
            }
            SegmentedButton(
                selected = reverseMode,
                onClick = {
                    reverseMode = true
                    secondInputText = "40"
                },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                modifier = Modifier.testTag("margin_mode_target")
            ) {
                Text("Target Margin %")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DecimalInputField(
                value = costText,
                onValueChange = { costText = it },
                label = "Cost (${currency.symbol})",
                modifier = Modifier
                    .weight(1f)
                    .testTag("margin_cost_input")
            )
            DecimalInputField(
                value = secondInputText,
                onValueChange = { secondInputText = it },
                label = if (reverseMode) "Target Margin (%)" else "Selling Price (${currency.symbol})",
                modifier = Modifier
                    .weight(1f)
                    .testTag("margin_second_input")
            )
        }

        DecimalInputField(
            value = fixedCostsText,
            onValueChange = { fixedCostsText = it },
            label = "Fixed Overhead Costs (optional, for Break-Even)",
            modifier = Modifier.fillMaxWidth()
        )

        val profitPositive = result.grossProfit >= 0.0
        CalcHighlightCard(
            title = if (reverseMode) "Required Selling Price" else "Gross Profit Margin",
            primaryValue = if (reverseMode) {
                CurrencyCatalog.formatMoney(result.sellingPrice, currency)
            } else {
                String.format(Locale.US, "%.2f%%", result.profitMarginPercent)
            },
            subtitle = if (currency.code != baseCurrency.code) {
                val convertedProfit = CurrencyCatalog.convert(result.grossProfit, currency.code, baseCurrency.code, ratesMap)
                "Net profit in ${baseCurrency.code}: ${CurrencyCatalog.formatMoney(convertedProfit, baseCurrency)}"
            } else {
                "Profit per unit: ${CurrencyCatalog.formatMoney(result.grossProfit, currency)}"
            },
            accentColor = if (profitPositive) IncomeGreen else ExpenseCoral
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricStatPill(
                    label = "Gross Profit",
                    value = CurrencyCatalog.formatMoney(result.grossProfit, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = if (profitPositive) IncomeGreen else ExpenseCoral,
                    modifier = Modifier.weight(1f)
                )
                MetricStatPill(
                    label = "Markup %",
                    value = String.format(Locale.US, "%.2f%%", result.markupPercent),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            if (result.sellingPrice > 0.0) {
                val costShare = (result.cost / result.sellingPrice).toFloat().coerceIn(0f, 1f)
                val profitShare = (1f - costShare).coerceIn(0f, 1f)
                Spacer(modifier = Modifier.height(8.dp))
                SplitRatioBar(
                    firstLabel = "Cost ${String.format(Locale.US, "%.0f%%", costShare * 100)}",
                    secondLabel = "Margin ${String.format(Locale.US, "%.0f%%", profitShare * 100)}",
                    firstFraction = costShare,
                    firstColor = MaterialTheme.colorScheme.secondary,
                    secondColor = IncomeGreen
                )
            }

            if (result.breakEvenUnits != null && result.breakEvenRevenue != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Break-Even: ${ceil(result.breakEvenUnits).toInt()} units (${CurrencyCatalog.formatMoney(result.breakEvenRevenue, currency)} revenue)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompoundCalculatorCard(currency: CurrencyRateEntity) {
    var principalText by remember { mutableStateOf("1000") }
    var monthlyText by remember { mutableStateOf("200") }
    var rateText by remember { mutableStateOf("8.5") }
    var yearsText by remember { mutableStateOf("10") }
    var compoundsPerYear by remember { mutableIntStateOf(12) }

    val result = remember(principalText, monthlyText, rateText, yearsText, compoundsPerYear) {
        FinancialCalculators.calculateCompoundInterest(
            initialPrincipal = principalText.toDoubleOrNull() ?: 0.0,
            monthlyContribution = monthlyText.toDoubleOrNull() ?: 0.0,
            annualRatePercent = rateText.toDoubleOrNull() ?: 0.0,
            years = yearsText.toDoubleOrNull() ?: 0.0,
            compoundsPerYear = compoundsPerYear
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DecimalInputField(
                value = principalText,
                onValueChange = { principalText = it },
                label = "Initial (${currency.symbol})",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = monthlyText,
                onValueChange = { monthlyText = it },
                label = "Monthly Add (${currency.symbol})",
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DecimalInputField(
                value = rateText,
                onValueChange = { rateText = it },
                label = "Annual Rate (%)",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = yearsText,
                onValueChange = { yearsText = it },
                label = "Years",
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(12 to "Monthly", 4 to "Quarterly", 1 to "Yearly").forEach { (freq, label) ->
                FilterChip(
                    selected = compoundsPerYear == freq,
                    onClick = { compoundsPerYear = freq },
                    label = { Text(label) }
                )
            }
        }

        CalcHighlightCard(
            title = "Projected Future Value",
            primaryValue = CurrencyCatalog.formatMoney(result.futureValue, currency),
            subtitle = "Growth multiplier: ${String.format(Locale.US, "%.2fx", result.growthMultiplier)} • EAY ${String.format(Locale.US, "%.2f%%", result.effectiveAnnualYieldPercent)}",
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatPill(
                    label = "Total Invested",
                    value = CurrencyCatalog.formatCompactMoney(result.totalContributions, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricStatPill(
                    label = "Interest Earned",
                    value = CurrencyCatalog.formatCompactMoney(result.totalInterestEarned, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            if (result.futureValue > 0.0) {
                val contribShare = (result.totalContributions / result.futureValue).toFloat().coerceIn(0f, 1f)
                Spacer(modifier = Modifier.height(8.dp))
                SplitRatioBar(
                    firstLabel = "Invested ${String.format(Locale.US, "%.0f%%", contribShare * 100)}",
                    secondLabel = "Interest ${String.format(Locale.US, "%.0f%%", (1f - contribShare) * 100)}",
                    firstFraction = contribShare,
                    firstColor = MaterialTheme.colorScheme.secondary,
                    secondColor = IncomeGreen
                )
            }
        }
    }
}

@Composable
fun LoanCalculatorCard(currency: CurrencyRateEntity) {
    var amountText by remember { mutableStateOf("25000") }
    var rateText by remember { mutableStateOf("7.5") }
    var tenureText by remember { mutableStateOf("36") }
    var isYears by remember { mutableStateOf(false) }

    val months = ((tenureText.toDoubleOrNull() ?: 1.0) * if (isYears) 12.0 else 1.0).toInt().coerceAtLeast(1)
    val result = remember(amountText, rateText, months) {
        FinancialCalculators.calculateLoanEmi(
            principal = amountText.toDoubleOrNull() ?: 0.0,
            annualRatePercent = rateText.toDoubleOrNull() ?: 0.0,
            tenureMonths = months
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DecimalInputField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "Loan Principal (${currency.symbol})",
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DecimalInputField(
                value = rateText,
                onValueChange = { rateText = it },
                label = "Interest Rate (%/yr)",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = tenureText,
                onValueChange = { tenureText = it },
                label = if (isYears) "Tenure (Years)" else "Tenure (Months)",
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !isYears, onClick = { isYears = false }, label = { Text("Months") })
            FilterChip(selected = isYears, onClick = { isYears = true }, label = { Text("Years") })
        }

        CalcHighlightCard(
            title = "Monthly EMI Payment",
            primaryValue = CurrencyCatalog.formatMoney(result.monthlyPayment, currency),
            subtitle = "Over $months monthly installments",
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatPill(
                    label = "Total Interest",
                    value = CurrencyCatalog.formatCompactMoney(result.totalInterest, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = ExpenseCoral,
                    modifier = Modifier.weight(1f)
                )
                MetricStatPill(
                    label = "Total Repayment",
                    value = CurrencyCatalog.formatCompactMoney(result.totalPayment, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            if (result.totalPayment > 0.0) {
                val principalShare = (result.principalAmount / result.totalPayment).toFloat().coerceIn(0f, 1f)
                Spacer(modifier = Modifier.height(8.dp))
                SplitRatioBar(
                    firstLabel = "Principal ${String.format(Locale.US, "%.0f%%", principalShare * 100)}",
                    secondLabel = "Interest ${String.format(Locale.US, "%.0f%%", (1f - principalShare) * 100)}",
                    firstFraction = principalShare,
                    firstColor = MaterialTheme.colorScheme.primary,
                    secondColor = ExpenseCoral
                )
            }
        }
    }
}

@Composable
fun RoiCalculatorCard(currency: CurrencyRateEntity) {
    var initialText by remember { mutableStateOf("5000") }
    var finalText by remember { mutableStateOf("7250") }
    var yearsText by remember { mutableStateOf("2.5") }

    val result = remember(initialText, finalText, yearsText) {
        FinancialCalculators.calculateRoi(
            initialInvestment = initialText.toDoubleOrNull() ?: 0.0,
            finalValue = finalText.toDoubleOrNull() ?: 0.0,
            years = yearsText.toDoubleOrNull() ?: 1.0
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DecimalInputField(
                value = initialText,
                onValueChange = { initialText = it },
                label = "Invested (${currency.symbol})",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = finalText,
                onValueChange = { finalText = it },
                label = "Final Value (${currency.symbol})",
                modifier = Modifier.weight(1f)
            )
        }
        DecimalInputField(
            value = yearsText,
            onValueChange = { yearsText = it },
            label = "Holding Period (Years)",
            modifier = Modifier.fillMaxWidth()
        )

        val gainPositive = result.netGain >= 0.0
        CalcHighlightCard(
            title = "Total Return on Investment (ROI)",
            primaryValue = String.format(Locale.US, "%+.2f%%", result.totalRoiPercent),
            subtitle = "Net gain: ${CurrencyCatalog.formatMoney(result.netGain, currency, showSign = true)}",
            accentColor = if (gainPositive) IncomeGreen else ExpenseCoral
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatPill(
                    label = "Annualized CAGR",
                    value = String.format(Locale.US, "%+.2f%%", result.annualizedCagrPercent),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = if (gainPositive) IncomeGreen else ExpenseCoral,
                    modifier = Modifier.weight(1f)
                )
                MetricStatPill(
                    label = "Net Profit/Loss",
                    value = CurrencyCatalog.formatCompactMoney(result.netGain, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun DiscountTaxSplitCard(currency: CurrencyRateEntity) {
    var priceText by remember { mutableStateOf("120") }
    var discountText by remember { mutableStateOf("15") }
    var taxText by remember { mutableStateOf("8") }
    var tipText by remember { mutableStateOf("10") }
    var splitText by remember { mutableStateOf("2") }

    val result = remember(priceText, discountText, taxText, tipText, splitText) {
        FinancialCalculators.calculateDiscountTaxSplit(
            originalPrice = priceText.toDoubleOrNull() ?: 0.0,
            discountPercent = discountText.toDoubleOrNull() ?: 0.0,
            taxPercent = taxText.toDoubleOrNull() ?: 0.0,
            tipPercent = tipText.toDoubleOrNull() ?: 0.0,
            splitCount = splitText.toIntOrNull() ?: 1
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DecimalInputField(
                value = priceText,
                onValueChange = { priceText = it },
                label = "Base Price (${currency.symbol})",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = discountText,
                onValueChange = { discountText = it },
                label = "Discount (%)",
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DecimalInputField(
                value = taxText,
                onValueChange = { taxText = it },
                label = "Tax / VAT (%)",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = tipText,
                onValueChange = { tipText = it },
                label = "Tip / Fee (%)",
                modifier = Modifier.weight(1f)
            )
            DecimalInputField(
                value = splitText,
                onValueChange = { splitText = it.filter { c -> c.isDigit() } },
                label = "Split",
                modifier = Modifier.weight(0.75f)
            )
        }

        CalcHighlightCard(
            title = "Final Payable Total",
            primaryValue = CurrencyCatalog.formatMoney(result.grandTotal, currency),
            subtitle = "Per person: ${CurrencyCatalog.formatMoney(result.perPersonAmount, currency)}",
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricStatPill(
                    label = "Saved",
                    value = CurrencyCatalog.formatMoney(result.discountAmount, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricStatPill(
                    label = "Tax",
                    value = CurrencyCatalog.formatMoney(result.taxAmount, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricStatPill(
                    label = "Tip",
                    value = CurrencyCatalog.formatMoney(result.tipAmount, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun BudgetAllocatorCard(currency: CurrencyRateEntity) {
    var incomeText by remember { mutableStateOf("4000") }
    var needsSlider by remember { mutableFloatStateOf(50f) }
    var wantsSlider by remember { mutableFloatStateOf(30f) }
    var savingsSlider by remember { mutableFloatStateOf(20f) }

    val result = remember(incomeText, needsSlider, wantsSlider, savingsSlider) {
        FinancialCalculators.calculateBudgetAllocation(
            income = incomeText.toDoubleOrNull() ?: 0.0,
            needsPercent = needsSlider.toDouble(),
            wantsPercent = wantsSlider.toDouble(),
            savingsPercent = savingsSlider.toDouble()
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DecimalInputField(
            value = incomeText,
            onValueChange = { incomeText = it },
            label = "Monthly Net Income (${currency.symbol})",
            modifier = Modifier.fillMaxWidth()
        )

        Column {
            Text(
                text = "Needs (${result.needsPercent.toInt()}%): ${CurrencyCatalog.formatMoney(result.needsAmount, currency)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Slider(
                value = needsSlider,
                onValueChange = { needsSlider = it },
                valueRange = 10f..80f
            )
            Text(
                text = "Wants (${result.wantsPercent.toInt()}%): ${CurrencyCatalog.formatMoney(result.wantsAmount, currency)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Slider(
                value = wantsSlider,
                onValueChange = { wantsSlider = it },
                valueRange = 5f..60f
            )
            Text(
                text = "Savings & Goals (${result.savingsPercent.toInt()}%): ${CurrencyCatalog.formatMoney(result.savingsAmount, currency)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = IncomeGreen
            )
            Slider(
                value = savingsSlider,
                onValueChange = { savingsSlider = it },
                valueRange = 5f..70f
            )
        }

        CalcHighlightCard(
            title = "Recommended Monthly Savings",
            primaryValue = CurrencyCatalog.formatMoney(result.savingsAmount, currency),
            subtitle = "Annualized savings potential: ${CurrencyCatalog.formatMoney(result.savingsAmount * 12, currency)}/yr",
            accentColor = IncomeGreen
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricStatPill(
                    label = "Needs",
                    value = CurrencyCatalog.formatCompactMoney(result.needsAmount, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricStatPill(
                    label = "Wants",
                    value = CurrencyCatalog.formatCompactMoney(result.wantsAmount, currency),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DecimalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            onValueChange(input.filter { it.isDigit() || it == '.' })
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    )
}

@Composable
private fun CalcHighlightCard(
    title: String,
    primaryValue: String,
    subtitle: String,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = primaryValue,
                style = MonoTextStyles.HeroAmount,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}

@Composable
private fun SplitRatioBar(
    firstLabel: String,
    secondLabel: String,
    firstFraction: Float,
    firstColor: Color,
    secondColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = firstLabel, style = MaterialTheme.typography.labelMedium)
            Text(text = secondLabel, style = MaterialTheme.typography.labelMedium, color = secondColor)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(secondColor)
        ) {
            if (firstFraction > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(firstFraction.coerceIn(0f, 1f))
                        .background(firstColor)
                )
            }
        }
    }
}
