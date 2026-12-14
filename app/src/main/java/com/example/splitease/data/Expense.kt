package com.example.splitease.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    /** Amount in the currency's smallest unit (for example, cents). */
    val amountMinor: Long,
    val category: String = ExpenseCategory.OTHER.name,
    val createdAt: Long = System.currentTimeMillis(),
)
