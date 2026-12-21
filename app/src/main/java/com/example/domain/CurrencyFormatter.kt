package com.example.domain

import com.example.data.NumberFormatMode
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyFormatter {
    val presetCurrencies = listOf("FCFA", "XOF", "EUR", "USD", "MAD", "GHS", "NGN", "CAD")

    fun formatAmount(
        amount: Double,
        currencyCode: String = "FCFA",
        formatMode: NumberFormatMode = NumberFormatMode.ESPACE,
        showDecimalsIfNeeded: Boolean = false
    ): String {
        val safeAmount = if (amount.isFinite()) amount else 0.0
        val sign = if (safeAmount < 0) "-" else ""
        val absVal = abs(safeAmount)
        val hasDecimals = showDecimalsIfNeeded && (absVal % 1.0) >= 0.01 && absVal < 1000.0
        val integerPart = if (hasDecimals) absVal.toLong() else absVal.roundToLong()
        val grouped = groupDigits(integerPart.toString(), formatMode.separator)
        val decimalSuffix = if (hasDecimals) {
            val decimals = ((absVal - integerPart) * 10).roundToLong().coerceIn(0, 9)
            if (decimals > 0) ",$decimals" else ""
        } else ""
        val cleanCurrency = currencyCode.trim().ifEmpty { "FCFA" }
        return "$sign$grouped$decimalSuffix $cleanCurrency"
    }

    fun formatCompact(
        amount: Double,
        currencyCode: String = "FCFA",
        formatMode: NumberFormatMode = NumberFormatMode.ESPACE
    ): String {
        val absVal = abs(amount)
        return when {
            absVal >= 1_000_000.0 -> {
                val value = amount / 1_000_000.0
                val text = String.format(java.util.Locale.FRENCH, "%.1f", value).replace(",0", "")
                "$text M $currencyCode"
            }
            absVal >= 100_000.0 -> {
                val value = (amount / 1_000.0).roundToLong()
                "$value k $currencyCode"
            }
            else -> formatAmount(amount, currencyCode, formatMode)
        }
    }

    private fun groupDigits(digits: String, separator: Char): String {
        val sb = StringBuilder()
        val len = digits.length
        for (i in 0 until len) {
            sb.append(digits[i])
            val remaining = len - i - 1
            if (remaining > 0 && remaining % 3 == 0) {
                sb.append(separator)
            }
        }
        return sb.toString()
    }
}
