package com.example.domain

import com.example.data.local.CurrencyRateEntity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object CurrencyCatalog {

    val defaultCurrencies: List<CurrencyRateEntity> = listOf(
        CurrencyRateEntity("USD", "US Dollar", "$", "🇺🇸", 2, 1.0000, isPinned = true),
        CurrencyRateEntity("EUR", "Euro", "€", "🇪🇺", 2, 0.9250, isPinned = true),
        CurrencyRateEntity("GBP", "British Pound", "£", "🇬🇧", 2, 0.7880, isPinned = true),
        CurrencyRateEntity("INR", "Indian Rupee", "₹", "🇮🇳", 2, 84.5000, isPinned = true),
        CurrencyRateEntity("JPY", "Japanese Yen", "¥", "🇯🇵", 0, 152.4000, isPinned = true),
        CurrencyRateEntity("CAD", "Canadian Dollar", "C$", "🇨🇦", 2, 1.3950, isPinned = true),
        CurrencyRateEntity("AUD", "Australian Dollar", "A$", "🇦🇺", 2, 1.5250, isPinned = false),
        CurrencyRateEntity("CHF", "Swiss Franc", "CHF", "🇨🇭", 2, 0.8820, isPinned = false),
        CurrencyRateEntity("CNY", "Chinese Yuan", "¥", "🇨🇳", 2, 7.2400, isPinned = false),
        CurrencyRateEntity("SGD", "Singapore Dollar", "S$", "🇸🇬", 2, 1.3420, isPinned = false),
        CurrencyRateEntity("AED", "UAE Dirham", "د.إ", "🇦🇪", 2, 3.6725, isPinned = false),
        CurrencyRateEntity("SAR", "Saudi Riyal", "﷼", "🇸🇦", 2, 3.7500, isPinned = false),
        CurrencyRateEntity("KRW", "South Korean Won", "₩", "🇰🇷", 0, 1395.0000, isPinned = false),
        CurrencyRateEntity("HKD", "Hong Kong Dollar", "HK$", "🇭🇰", 2, 7.7800, isPinned = false),
        CurrencyRateEntity("NZD", "New Zealand Dollar", "NZ$", "🇳🇿", 2, 1.6850, isPinned = false),
        CurrencyRateEntity("BRL", "Brazilian Real", "R$", "🇧🇷", 2, 5.7800, isPinned = false),
        CurrencyRateEntity("MXN", "Mexican Peso", "MX$", "🇲🇽", 2, 20.1500, isPinned = false),
        CurrencyRateEntity("ZAR", "South African Rand", "R", "🇿🇦", 2, 18.0500, isPinned = false),
        CurrencyRateEntity("TRY", "Turkish Lira", "₺", "🇹🇷", 2, 34.6000, isPinned = false),
        CurrencyRateEntity("RUB", "Russian Ruble", "₽", "🇷🇺", 2, 98.5000, isPinned = false),
        CurrencyRateEntity("THB", "Thai Baht", "฿", "🇹🇭", 2, 34.2000, isPinned = false),
        CurrencyRateEntity("IDR", "Indonesian Rupiah", "Rp", "🇮🇩", 0, 15850.0000, isPinned = false),
        CurrencyRateEntity("MYR", "Malaysian Ringgit", "RM", "🇲🇾", 2, 4.4200, isPinned = false),
        CurrencyRateEntity("PHP", "Philippine Peso", "₱", "🇵🇭", 2, 58.6000, isPinned = false),
        CurrencyRateEntity("VND", "Vietnamese Dong", "₫", "🇻🇳", 0, 25350.0000, isPinned = false),
        CurrencyRateEntity("PLN", "Polish Zloty", "zł", "🇵🇱", 2, 4.0600, isPinned = false),
        CurrencyRateEntity("SEK", "Swedish Krona", "kr", "🇸🇪", 2, 10.8500, isPinned = false),
        CurrencyRateEntity("NOK", "Norwegian Krone", "kr", "🇳🇴", 2, 11.0200, isPinned = false),
        CurrencyRateEntity("DKK", "Danish Krone", "kr", "🇩🇰", 2, 6.9000, isPinned = false),
        CurrencyRateEntity("TWD", "New Taiwan Dollar", "NT$", "🇹🇼", 2, 32.4500, isPinned = false),
        CurrencyRateEntity("PKR", "Pakistani Rupee", "₨", "🇵🇰", 2, 278.0000, isPinned = false),
        CurrencyRateEntity("BDT", "Bangladeshi Taka", "৳", "🇧🇩", 2, 119.5000, isPinned = false),
        CurrencyRateEntity("EGP", "Egyptian Pound", "E£", "🇪🇬", 2, 49.4000, isPinned = false),
        CurrencyRateEntity("NGN", "Nigerian Naira", "₦", "🇳🇬", 2, 1660.0000, isPinned = false),
        CurrencyRateEntity("KES", "Kenyan Shilling", "KSh", "🇰🇪", 2, 129.0000, isPinned = false),
        CurrencyRateEntity("KWD", "Kuwaiti Dinar", "KD", "🇰🇼", 3, 0.3070, isPinned = false),
        CurrencyRateEntity("QAR", "Qatari Riyal", "QR", "🇶🇦", 2, 3.6400, isPinned = false),
        CurrencyRateEntity("ILS", "Israeli Shekel", "₪", "🇮🇱", 2, 3.7400, isPinned = false),
        CurrencyRateEntity("CZK", "Czech Koruna", "Kč", "🇨🇿", 2, 23.6000, isPinned = false),
        CurrencyRateEntity("HUF", "Hungarian Forint", "Ft", "🇭🇺", 0, 382.0000, isPinned = false),
        CurrencyRateEntity("RON", "Romanian Leu", "lei", "🇷🇴", 2, 4.6000, isPinned = false),
        CurrencyRateEntity("CLP", "Chilean Peso", "CLP$", "🇨🇱", 0, 975.0000, isPinned = false),
        CurrencyRateEntity("COP", "Colombian Peso", "COL$", "🇨🇴", 0, 4410.0000, isPinned = false),
        CurrencyRateEntity("PEN", "Peruvian Sol", "S/", "🇵🇪", 2, 3.7800, isPinned = false),
        CurrencyRateEntity("ARS", "Argentine Peso", "AR$", "🇦🇷", 2, 1005.0000, isPinned = false),
        CurrencyRateEntity("LKR", "Sri Lankan Rupee", "Rs", "🇱🇰", 2, 292.0000, isPinned = false),
        CurrencyRateEntity("NPR", "Nepalese Rupee", "रू", "🇳🇵", 2, 135.2000, isPinned = false),
        CurrencyRateEntity("MAD", "Moroccan Dirham", "MAD", "🇲🇦", 2, 9.9500, isPinned = false),
        CurrencyRateEntity("UAH", "Ukrainian Hryvnia", "₴", "🇺🇦", 2, 41.3500, isPinned = false),
        CurrencyRateEntity("BHD", "Bahraini Dinar", "BD", "🇧🇭", 3, 0.3760, isPinned = false),
        CurrencyRateEntity("OMR", "Omani Rial", "OMR", "🇴🇲", 3, 0.3845, isPinned = false),
        CurrencyRateEntity("JOD", "Jordanian Dinar", "JD", "🇯🇴", 3, 0.7090, isPinned = false)
    )

    private val defaultRateMap: Map<String, CurrencyRateEntity> =
        defaultCurrencies.associateBy { it.code }

    fun convert(
        amount: Double,
        fromCode: String,
        toCode: String,
        ratesMap: Map<String, CurrencyRateEntity>
    ): Double {
        if (fromCode == toCode) return amount
        val fromRate = (ratesMap[fromCode] ?: defaultRateMap[fromCode])?.ratePerUsd ?: 1.0
        val toRate = (ratesMap[toCode] ?: defaultRateMap[toCode])?.ratePerUsd ?: 1.0
        if (fromRate <= 0.0) return 0.0
        return (amount / fromRate) * toRate
    }

    fun getCurrency(code: String, ratesMap: Map<String, CurrencyRateEntity>): CurrencyRateEntity {
        return ratesMap[code] ?: defaultRateMap[code] ?: defaultCurrencies.first()
    }

    fun formatMoney(
        amount: Double,
        currency: CurrencyRateEntity,
        includeCode: Boolean = false,
        showSign: Boolean = false
    ): String {
        val absValue = abs(amount)
        val pattern = when (currency.decimalPlaces) {
            0 -> "#,##0"
            3 -> "#,##0.000"
            else -> "#,##0.00"
        }
        val formatter = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        val formattedNumber = formatter.format(absValue)
        val sign = when {
            amount < -0.0001 -> "-"
            showSign && amount > 0.0001 -> "+"
            else -> ""
        }
        val core = "$sign${currency.symbol}$formattedNumber"
        return if (includeCode) "$core ${currency.code}" else core
    }

    fun formatCompactMoney(amount: Double, currency: CurrencyRateEntity): String {
        val absValue = abs(amount)
        val sign = if (amount < -0.0001) "-" else ""
        val suffix: String
        val scaled: Double
        when {
            absValue >= 1_000_000_000 -> {
                scaled = absValue / 1_000_000_000.0
                suffix = "B"
            }
            absValue >= 1_000_000 -> {
                scaled = absValue / 1_000_000.0
                suffix = "M"
            }
            absValue >= 100_000 -> {
                scaled = absValue / 1_000.0
                suffix = "K"
            }
            else -> return formatMoney(amount, currency)
        }
        val fmt = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US)).format(scaled)
        return "$sign${currency.symbol}$fmt$suffix"
    }

    fun formatRate(rate: Double): String {
        val pattern = when {
            rate >= 100.0 -> "#,##0.00"
            rate >= 1.0 -> "#,##0.0000"
            else -> "0.00000"
        }
        return DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(rate)
    }
}
