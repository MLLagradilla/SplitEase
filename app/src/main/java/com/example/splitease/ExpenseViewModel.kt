package com.example.splitease

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.splitease.data.Currency
import com.example.splitease.data.Expense
import com.example.splitease.data.ExpenseCategory
import com.example.splitease.data.ExpenseRepository
import com.example.splitease.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val repository: ExpenseRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val expenses: StateFlow<List<Expense>> = repository.expenses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val monthlyLimitMinor: StateFlow<Long> = preferencesRepository.monthlyLimitMinor
    val selectedCurrency: StateFlow<Currency> = preferencesRepository.selectedCurrency

    private var recentlyDeletedExpense: Expense? = null

    fun addExpense(title: String, amountMinor: Long, category: ExpenseCategory = ExpenseCategory.OTHER) {
        viewModelScope.launch {
            repository.addExpense(title, amountMinor, category)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        recentlyDeletedExpense = expense
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun undoDeleteExpense() {
        val expenseToRestore = recentlyDeletedExpense ?: return
        viewModelScope.launch {
            repository.insertExpense(expenseToRestore)
            recentlyDeletedExpense = null
        }
    }

    fun updateMonthlyLimit(limitMinor: Long) {
        preferencesRepository.setMonthlyLimit(limitMinor)
    }

    fun setCurrency(currency: Currency) {
        preferencesRepository.setCurrency(currency)
    }

    class Factory(
        private val repository: ExpenseRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ExpenseViewModel::class.java))
            return ExpenseViewModel(repository, preferencesRepository) as T
        }
    }
}
