package com.example.domain

import kotlin.math.pow

/**
 * Pure offline financial calculation engine covering margins, markups,
 * break-even analysis, compound interest, loan EMI, ROI/CAGR, discounts/tax/split,
 * and 50/30/20 budgeting.
 */
object FinancialCalculators {

    data class MarginResult(
        val cost: Double,
        val sellingPrice: Double,
        val grossProfit: Double,
        val profitMarginPercent: Double,
        val markupPercent: Double,
        val costRatioPercent: Double,
        val breakEvenUnits: Double?,
        val breakEvenRevenue: Double?
    )

    /**
     * Mode A: Calculate margin & markup from Cost Price and Selling Price.
     */
    fun calculateMarginFromPrices(
        cost: Double,
        sellingPrice: Double,
        fixedCosts: Double = 0.0
    ): MarginResult {
        val grossProfit = sellingPrice - cost
        val marginPct = if (sellingPrice > 0.0) (grossProfit / sellingPrice) * 100.0 else 0.0
        val markupPct = if (cost > 0.0) (grossProfit / cost) * 100.0 else 0.0
        val costRatioPct = if (sellingPrice > 0.0) (cost / sellingPrice) * 100.0 else 0.0
        val breakEvenUnits = if (fixedCosts > 0.0 && grossProfit > 0.0) fixedCosts / grossProfit else null
        val breakEvenRevenue = breakEvenUnits?.let { it * sellingPrice }

        return MarginResult(
            cost = cost,
            sellingPrice = sellingPrice,
            grossProfit = grossProfit,
            profitMarginPercent = marginPct,
            markupPercent = markupPct,
            costRatioPercent = costRatioPct,
            breakEvenUnits = breakEvenUnits,
            breakEvenRevenue = breakEvenRevenue
        )
    }

    /**
     * Mode B: Calculate target Selling Price given Cost Price and desired Profit Margin %.
     * Formula: SellingPrice = Cost / (1 - Margin%)
     */
    fun calculateSellingPriceForTargetMargin(
        cost: Double,
        targetMarginPercent: Double,
        fixedCosts: Double = 0.0
    ): MarginResult {
        val clampedMargin = targetMarginPercent.coerceIn(0.0, 99.9)
        val divisor = 1.0 - (clampedMargin / 100.0)
        val sellingPrice = if (divisor > 0.0) cost / divisor else cost
        return calculateMarginFromPrices(cost, sellingPrice, fixedCosts)
    }

    data class CompoundInterestResult(
        val futureValue: Double,
        val totalContributions: Double,
        val totalInterestEarned: Double,
        val effectiveAnnualYieldPercent: Double,
        val growthMultiplier: Double
    )

    fun calculateCompoundInterest(
        initialPrincipal: Double,
        monthlyContribution: Double,
        annualRatePercent: Double,
        years: Double,
        compoundsPerYear: Int = 12
    ): CompoundInterestResult {
        val r = annualRatePercent / 100.0
        val n = compoundsPerYear.coerceAtLeast(1)
        val t = years.coerceAtLeast(0.0)
        val totalMonths = (t * 12.0).toInt()
        val totalContributions = initialPrincipal + (monthlyContribution * totalMonths)

        val futureValue = if (r == 0.0) {
            totalContributions
        } else {
            val principalGrowth = initialPrincipal * (1.0 + r / n).pow(n * t)
            // Monthly contribution compounded at equivalent monthly rate
            val monthlyRate = (1.0 + r / n).pow(n / 12.0) - 1.0
            val contribGrowth = if (monthlyRate > 0.0 && totalMonths > 0) {
                monthlyContribution * (((1.0 + monthlyRate).pow(totalMonths) - 1.0) / monthlyRate)
            } else {
                monthlyContribution * totalMonths
            }
            principalGrowth + contribGrowth
        }

        val interestEarned = futureValue - totalContributions
        val eay = ((1.0 + r / n).pow(n) - 1.0) * 100.0
        val multiplier = if (totalContributions > 0.0) futureValue / totalContributions else 1.0

        return CompoundInterestResult(
            futureValue = futureValue,
            totalContributions = totalContributions,
            totalInterestEarned = interestEarned,
            effectiveAnnualYieldPercent = eay,
            growthMultiplier = multiplier
        )
    }

    data class LoanEmiResult(
        val monthlyPayment: Double,
        val totalPayment: Double,
        val totalInterest: Double,
        val principalAmount: Double,
        val interestPercentOfTotal: Double
    )

    fun calculateLoanEmi(
        principal: Double,
        annualRatePercent: Double,
        tenureMonths: Int
    ): LoanEmiResult {
        val months = tenureMonths.coerceAtLeast(1)
        val monthlyRate = (annualRatePercent / 100.0) / 12.0
        val emi = if (monthlyRate <= 0.0) {
            principal / months
        } else {
            val factor = (1.0 + monthlyRate).pow(months)
            principal * monthlyRate * factor / (factor - 1.0)
        }
        val totalPayment = emi * months
        val totalInterest = (totalPayment - principal).coerceAtLeast(0.0)
        val interestShare = if (totalPayment > 0.0) (totalInterest / totalPayment) * 100.0 else 0.0

        return LoanEmiResult(
            monthlyPayment = emi,
            totalPayment = totalPayment,
            totalInterest = totalInterest,
            principalAmount = principal,
            interestPercentOfTotal = interestShare
        )
    }

    data class RoiResult(
        val initialInvestment: Double,
        val finalValue: Double,
        val netGain: Double,
        val totalRoiPercent: Double,
        val annualizedCagrPercent: Double
    )

    fun calculateRoi(
        initialInvestment: Double,
        finalValue: Double,
        years: Double
    ): RoiResult {
        val netGain = finalValue - initialInvestment
        val roiPct = if (initialInvestment > 0.0) (netGain / initialInvestment) * 100.0 else 0.0
        val cagrPct = if (initialInvestment > 0.0 && finalValue > 0.0 && years > 0.0) {
            ((finalValue / initialInvestment).pow(1.0 / years) - 1.0) * 100.0
        } else {
            0.0
        }
        return RoiResult(
            initialInvestment = initialInvestment,
            finalValue = finalValue,
            netGain = netGain,
            totalRoiPercent = roiPct,
            annualizedCagrPercent = cagrPct
        )
    }

    data class DiscountTaxSplitResult(
        val originalPrice: Double,
        val discountAmount: Double,
        val discountedSubtotal: Double,
        val taxAmount: Double,
        val tipAmount: Double,
        val grandTotal: Double,
        val perPersonAmount: Double
    )

    fun calculateDiscountTaxSplit(
        originalPrice: Double,
        discountPercent: Double,
        taxPercent: Double,
        tipPercent: Double,
        splitCount: Int
    ): DiscountTaxSplitResult {
        val people = splitCount.coerceAtLeast(1)
        val discountAmt = originalPrice * (discountPercent.coerceIn(0.0, 100.0) / 100.0)
        val afterDiscount = (originalPrice - discountAmt).coerceAtLeast(0.0)
        val taxAmt = afterDiscount * (taxPercent.coerceAtLeast(0.0) / 100.0)
        val tipAmt = afterDiscount * (tipPercent.coerceAtLeast(0.0) / 100.0)
        val grandTotal = afterDiscount + taxAmt + tipAmt
        return DiscountTaxSplitResult(
            originalPrice = originalPrice,
            discountAmount = discountAmt,
            discountedSubtotal = afterDiscount,
            taxAmount = taxAmt,
            tipAmount = tipAmt,
            grandTotal = grandTotal,
            perPersonAmount = grandTotal / people
        )
    }

    data class BudgetAllocationResult(
        val totalIncome: Double,
        val needsAmount: Double,
        val wantsAmount: Double,
        val savingsAmount: Double,
        val needsPercent: Double,
        val wantsPercent: Double,
        val savingsPercent: Double
    )

    fun calculateBudgetAllocation(
        income: Double,
        needsPercent: Double = 50.0,
        wantsPercent: Double = 30.0,
        savingsPercent: Double = 20.0
    ): BudgetAllocationResult {
        val sum = (needsPercent + wantsPercent + savingsPercent).takeIf { it > 0.0 } ?: 100.0
        val nPct = (needsPercent / sum) * 100.0
        val wPct = (wantsPercent / sum) * 100.0
        val sPct = (savingsPercent / sum) * 100.0
        return BudgetAllocationResult(
            totalIncome = income,
            needsAmount = income * (nPct / 100.0),
            wantsAmount = income * (wPct / 100.0),
            savingsAmount = income * (sPct / 100.0),
            needsPercent = nPct,
            wantsPercent = wPct,
            savingsPercent = sPct
        )
    }
}
