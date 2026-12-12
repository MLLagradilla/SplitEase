package com.example.splitease.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao
) {
    val expenses: Flow<List<Expense>> = expenseDao.observeAll()

    suspend fun addExpense(title: String, amountMinor: Long) {
        expenseDao.insert(
            Expense(
                title = title.trim(),
                amountMinor = amountMinor
            )
        )
    }
}
