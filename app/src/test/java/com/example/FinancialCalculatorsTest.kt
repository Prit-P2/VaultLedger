package com.example

import com.example.domain.CurrencyCatalog
import com.example.domain.FinancialCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class FinancialCalculatorsTest {

    @Test
    fun marginFromPrices_calculatesMarginMarkupAndBreakEven() {
        val result = FinancialCalculators.calculateMarginFromPrices(
            cost = 60.0,
            sellingPrice = 100.0,
            fixedCosts = 4000.0
        )
        assertEquals(40.0, result.grossProfit, 0.001)
        assertEquals(40.0, result.profitMarginPercent, 0.001)
        assertEquals(66.6667, result.markupPercent, 0.01)
        assertNotNull(result.breakEvenUnits)
        assertEquals(100.0, result.breakEvenUnits!!, 0.001)
    }

    @Test
    fun targetMargin_calculatesRequiredSellingPrice() {
        val result = FinancialCalculators.calculateSellingPriceForTargetMargin(
            cost = 60.0,
            targetMarginPercent = 40.0
        )
        assertEquals(100.0, result.sellingPrice, 0.001)
        assertEquals(40.0, result.profitMarginPercent, 0.001)
    }

    @Test
    fun compoundInterest_calculatesGrowthAccurately() {
        val result = FinancialCalculators.calculateCompoundInterest(
            initialPrincipal = 1000.0,
            monthlyContribution = 100.0,
            annualRatePercent = 12.0,
            years = 1.0,
            compoundsPerYear = 12
        )
        assertEquals(2200.0, result.totalContributions, 0.01)
        assert(result.futureValue > 2300.0)
        assert(result.totalInterestEarned > 100.0)
    }

    @Test
    fun currencyConversion_roundTripAcrossWorldCurrencies() {
        val rates = CurrencyCatalog.defaultCurrencies.associateBy { it.code }
        val inInr = CurrencyCatalog.convert(100.0, "USD", "INR", rates)
        val backToUsd = CurrencyCatalog.convert(inInr, "INR", "USD", rates)
        assertEquals(100.0, backToUsd, 0.0001)

        val eurToJpy = CurrencyCatalog.convert(100.0, "EUR", "JPY", rates)
        assert(eurToJpy > 10000.0)
    }
}
