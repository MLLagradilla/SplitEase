package com.example.splitease.data

import java.util.Locale

enum class Currency(
    val symbol: String,
    val code: String,
    val displayName: String,
    val rateAgainstUSD: Double,
) {
    USD("$", "USD", "US Dollar ($)", 1.0),
    EUR("€", "EUR", "Euro (€)", 0.92),
    GBP("£", "GBP", "British Pound (£)", 0.79),
    JPY("¥", "JPY", "Japanese Yen (¥)", 155.0),
    INR("₹", "INR", "Indian Rupee (₹)", 85.0),
    CAD("CA$", "CAD", "Canadian Dollar (CA$)", 1.38),
    AUD("A$", "AUD", "Australian Dollar (A$)", 1.52);

    companion object {
        fun fromCode(code: String): Currency {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD
        }
    }
}

fun formatCurrency(amountMinor: Long, appCurrency: Currency = Currency.USD): String {
    val amountInCurrency = (amountMinor / 100.0) * appCurrency.rateAgainstUSD
    val formattedNumber = String.format(Locale.US, "%.2f", amountInCurrency)
    return "${appCurrency.symbol}$formattedNumber"
}
