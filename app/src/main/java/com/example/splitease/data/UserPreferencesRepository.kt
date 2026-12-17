package com.example.splitease.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface UserPreferencesRepository {
    val monthlyLimitMinor: StateFlow<Long>
    val selectedCurrency: StateFlow<Currency>
    fun setMonthlyLimit(limitMinor: Long)
    fun setCurrency(currency: Currency)
}

class DefaultUserPreferencesRepository(context: Context) : UserPreferencesRepository {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("splitease_prefs", Context.MODE_PRIVATE)

    private val _monthlyLimitMinor = MutableStateFlow(getMonthlyLimitFromPrefs())
    override val monthlyLimitMinor: StateFlow<Long> = _monthlyLimitMinor

    private val _selectedCurrency = MutableStateFlow(getCurrencyFromPrefs())
    override val selectedCurrency: StateFlow<Currency> = _selectedCurrency

    private fun getMonthlyLimitFromPrefs(): Long {
        return prefs.getLong(KEY_MONTHLY_LIMIT, 50000L) // Default $500.00
    }

    private fun getCurrencyFromPrefs(): Currency {
        val code = prefs.getString(KEY_CURRENCY, Currency.USD.code) ?: Currency.USD.code
        return Currency.fromCode(code)
    }

    override fun setMonthlyLimit(limitMinor: Long) {
        prefs.edit { putLong(KEY_MONTHLY_LIMIT, limitMinor) }
        _monthlyLimitMinor.value = limitMinor
    }

    override fun setCurrency(currency: Currency) {
        prefs.edit { putString(KEY_CURRENCY, currency.code) }
        _selectedCurrency.value = currency
    }

    companion object {
        private const val KEY_MONTHLY_LIMIT = "monthly_limit_minor"
        private const val KEY_CURRENCY = "selected_currency"
    }
}
