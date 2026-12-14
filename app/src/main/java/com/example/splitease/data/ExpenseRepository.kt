package com.example.splitease.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
) {
    val expenses: Flow<List<Expense>> = expenseDao.observeAll()

    suspend fun addExpense(title: String, amountMinor: Long, category: ExpenseCategory = ExpenseCategory.OTHER): Long {
        return expenseDao.insert(
            Expense(
                title = title.trim(),
                amountMinor = amountMinor,
                category = category.name,
            ),
        )
    }

    suspend fun updateExpense(expense: Expense) {
        expenseDao.update(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.delete(expense)
    }

    suspend fun insertExpense(expense: Expense): Long {
        return expenseDao.insert(expense)
    }
}
