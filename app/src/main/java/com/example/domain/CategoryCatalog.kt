package com.example.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryInfo(
    val name: String,
    val icon: ImageVector,
    val isIncomeCategory: Boolean = false
)

object CategoryCatalog {
    val incomeCategories = listOf(
        CategoryInfo("Salary", Icons.Rounded.Payments, true),
        CategoryInfo("Sales", Icons.Rounded.Storefront, true),
        CategoryInfo("Freelance", Icons.Rounded.Work, true),
        CategoryInfo("Investment", Icons.Rounded.TrendingUp, true),
        CategoryInfo("Bonus", Icons.Rounded.AccountBalanceWallet, true),
        CategoryInfo("Other Income", Icons.Rounded.Category, true)
    )

    val expenseCategories = listOf(
        CategoryInfo("Food & Dining", Icons.Rounded.Restaurant, false),
        CategoryInfo("Housing & Rent", Icons.Rounded.Home, false),
        CategoryInfo("Inventory & Cost", Icons.Rounded.Inventory2, false),
        CategoryInfo("Utilities & Bills", Icons.Rounded.Bolt, false),
        CategoryInfo("Transport", Icons.Rounded.DirectionsCar, false),
        CategoryInfo("Shopping", Icons.Rounded.ShoppingBag, false),
        CategoryInfo("Marketing", Icons.Rounded.Campaign, false),
        CategoryInfo("Health", Icons.Rounded.LocalHospital, false),
        CategoryInfo("Education", Icons.Rounded.School, false),
        CategoryInfo("Savings Transfer", Icons.Rounded.Savings, false),
        CategoryInfo("Other Expense", Icons.Rounded.Category, false)
    )

    val goalCategories = listOf(
        CategoryInfo("Emergency Fund", Icons.Rounded.AccountBalance),
        CategoryInfo("Wealth & Invest", Icons.Rounded.TrendingUp),
        CategoryInfo("Travel", Icons.Rounded.Flight),
        CategoryInfo("Home & Property", Icons.Rounded.Home),
        CategoryInfo("Business Capital", Icons.Rounded.Storefront),
        CategoryInfo("Tech & Gear", Icons.Rounded.LaptopMac),
        CategoryInfo("Vehicle", Icons.Rounded.DirectionsCar),
        CategoryInfo("Education", Icons.Rounded.School),
        CategoryInfo("Custom Goal", Icons.Rounded.Savings)
    )

    fun iconForTransactionCategory(name: String): ImageVector {
        return (incomeCategories + expenseCategories)
            .firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?.icon ?: Icons.Rounded.Category
    }

    fun iconForGoalCategory(name: String): ImageVector {
        return goalCategories
            .firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?.icon ?: Icons.Rounded.Savings
    }
}
