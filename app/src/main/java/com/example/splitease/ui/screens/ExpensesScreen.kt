package com.example.splitease.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.splitease.ExpenseViewModel
import com.example.splitease.data.Currency
import com.example.splitease.data.Expense
import com.example.splitease.data.ExpenseCategory
import com.example.splitease.data.formatCurrency
import com.example.splitease.ui.components.CategoryChip
import com.example.splitease.ui.components.EditExpenseDialog
import com.example.splitease.ui.components.SetLimitDialog
import kotlinx.coroutines.launch

@Composable
fun ExpensesScreen(viewModel: ExpenseViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    val monthlyLimitMinor by viewModel.monthlyLimitMinor.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FOOD) }

    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var showLimitDialog by remember { mutableStateOf(false) }
    var showCurrencyDropdown by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val totalSpentMinor = expenses.sumOf { it.amountMinor }
    val progress = if (monthlyLimitMinor > 0) (totalSpentMinor.toFloat() / monthlyLimitMinor.toFloat()).coerceIn(0f, 1f) else 0f
    val isOverLimit = totalSpentMinor >= monthlyLimitMinor
    val isNearLimit = !isOverLimit && (totalSpentMinor >= (monthlyLimitMinor * 0.8f))

    val isTitleValid = title.isNotBlank()
    val isAmountValid = (amountText.toBigDecimalOrNull()?.signum() ?: 0) > 0

    if (editingExpense != null) {
        EditExpenseDialog(
            expense = editingExpense!!,
            onDismiss = { editingExpense = null },
            onConfirm = { updated ->
                viewModel.updateExpense(updated)
                editingExpense = null
            },
        )
    }

    if (showLimitDialog) {
        SetLimitDialog(
            currentLimitMinor = monthlyLimitMinor,
            onDismiss = { showLimitDialog = false },
            onConfirm = { newLimit ->
                viewModel.updateMonthlyLimit(newLimit)
                showLimitDialog = false
            },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header Row with Currency Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("SplitEase", style = MaterialTheme.typography.headlineMedium)
                Box {
                    OutlinedButton(onClick = { showCurrencyDropdown = true }) {
                        Text(selectedCurrency.code)
                    }
                    DropdownMenu(
                        expanded = showCurrencyDropdown,
                        onDismissRequest = { showCurrencyDropdown = false },
                    ) {
                        Currency.entries.forEach { currency ->
                            DropdownMenuItem(
                                text = { Text(currency.displayName) },
                                onClick = {
                                    viewModel.setCurrency(currency)
                                    showCurrencyDropdown = false
                                },
                            )
                        }
                    }
                }
            }

            // Monthly Limit Card with Warning
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isOverLimit -> MaterialTheme.colorScheme.errorContainer
                        isNearLimit -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "Monthly Limit",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                "${formatCurrency(totalSpentMinor, selectedCurrency)} / ${formatCurrency(monthlyLimitMinor, selectedCurrency)}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        OutlinedButton(onClick = { showLimitDialog = true }) {
                            Text("Set Limit")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = when {
                            isOverLimit -> MaterialTheme.colorScheme.error
                            isNearLimit -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary
                        },
                    )

                    if (isOverLimit || isNearLimit) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Warning",
                                tint = if (isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                            )
                            Text(
                                text = if (isOverLimit) "Warning: You have exceeded your monthly limit!" else "Warning: You are near your monthly budget limit (80%+).",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(start = 6.dp),
                            )
                        }
                    }
                }
            }

            // Input fields
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Expense name") },
                isError = !isTitleValid && title.isNotEmpty(),
                supportingText = if (!isTitleValid && title.isNotEmpty()) {
                    { Text("Title cannot be blank", color = MaterialTheme.colorScheme.error) }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (${selectedCurrency.symbol})") },
                    isError = !isAmountValid && amountText.isNotEmpty(),
                    supportingText = if (!isAmountValid && amountText.isNotEmpty()) {
                        { Text("Enter a valid amount > 0", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        val amountMinor = amountText.toBigDecimalOrNull()
                            ?.movePointRight(2)
                            ?.toLong()
                        if (isTitleValid && (amountMinor != null) && (amountMinor > 0)) {
                            viewModel.addExpense(title, amountMinor, selectedCategory)
                            title = ""
                            amountText = ""
                        }
                    },
                    enabled = isTitleValid && isAmountValid,
                ) {
                    Text("Add")
                }
            }

            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ExpenseCategory.entries.forEach { category ->
                    CategoryChip(
                        category = category,
                        isSelected = category == selectedCategory,
                        onClick = { selectedCategory = category },
                    )
                }
            }

            Text("Recent expenses", style = MaterialTheme.typography.titleLarge)

            if (expenses.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            "No expenses logged yet.",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            "Add your daily expenses above to start tracking your budget!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(expenses, key = Expense::id) { expense ->
                        ExpenseItemRow(
                            expense = expense,
                            currency = selectedCurrency,
                            onEdit = { editingExpense = expense },
                            onDelete = {
                                viewModel.deleteExpense(expense)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Expense deleted",
                                        actionLabel = "UNDO",
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undoDeleteExpense()
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseItemRow(
    expense: Expense,
    currency: Currency,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val category = ExpenseCategory.fromString(expense.category)

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryChip(category = category)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    expense.title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    formatCurrency(expense.amountMinor, currency),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}
