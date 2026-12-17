package com.example.splitease.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splitease.ExpenseViewModel
import com.example.splitease.data.ExpenseCategory
import com.example.splitease.data.formatCurrency
import com.example.splitease.ui.components.CategoryChip
import com.example.splitease.ui.components.CategorySpend
import com.example.splitease.ui.components.SpendingPieChart
import java.util.Locale

@Composable
fun AnalyticsScreen(viewModel: ExpenseViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()

    val totalAmountMinor = expenses.sumOf { it.amountMinor }

    val categorySpends = ExpenseCategory.entries.mapNotNull { category ->
        val categoryExpenses = expenses.filter { it.category.equals(category.name, ignoreCase = true) }
        val categoryTotalMinor = categoryExpenses.sumOf { it.amountMinor }
        if (categoryTotalMinor > 0) {
            val percentage = if (totalAmountMinor > 0) (categoryTotalMinor.toFloat() / totalAmountMinor.toFloat()) * 100f else 0f
            CategorySpend(category, categoryTotalMinor, percentage)
        } else null
    }.sortedByDescending { it.amountMinor }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Spending Breakdown",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.Start),
        )

        SpendingPieChart(
            categorySpends = categorySpends,
            totalAmountMinor = totalAmountMinor,
            currency = selectedCurrency,
        )

        Text(
            "Category Totals",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.Start),
        )

        if (categorySpends.isEmpty()) {
            Text(
                "No spending data available to display.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(categorySpends) { spend ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CategoryChip(category = spend.category)
                            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    spend.category.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    "${String.format(Locale.getDefault(), "%.1f", spend.percentage)}% of total",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                formatCurrency(spend.amountMinor, selectedCurrency),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
