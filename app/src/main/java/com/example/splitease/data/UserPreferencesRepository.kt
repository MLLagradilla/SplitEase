package com.example.splitease.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UserPreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("splitease_prefs", Context.MODE_PRIVATE)

    private val _monthlyLimitMinor = MutableStateFlow(getMonthlyLimitFromPrefs())
    val monthlyLimitMinor: StateFlow<Long> = _monthlyLimitMinor

    private fun getMonthlyLimitFromPrefs(): Long {
        return prefs.getLong(KEY_MONTHLY_LIMIT, 50000L) // Default $500.00
    }

    fun setMonthlyLimit(limitMinor: Long) {
        prefs.edit { putLong(KEY_MONTHLY_LIMIT, limitMinor) }
        _monthlyLimitMinor.value = limitMinor
    }

    companion object {
        private const val KEY_MONTHLY_LIMIT = "monthly_limit_minor"
    }
}
