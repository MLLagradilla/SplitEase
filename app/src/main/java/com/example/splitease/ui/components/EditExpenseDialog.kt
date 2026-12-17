package com.example.splitease.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.splitease.data.Expense
import com.example.splitease.data.ExpenseCategory

@Composable
fun EditExpenseDialog(
    expense: Expense,
    onDismiss: () -> Unit,
    onConfirm: (updatedExpense: Expense) -> Unit,
) {
    var title by remember { mutableStateOf(expense.title) }
    var amountText by remember { mutableStateOf((expense.amountMinor / 100.0).toString()) }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.fromString(expense.category)) }

    val isTitleValid = title.isNotBlank()
    val isAmountValid = (amountText.toBigDecimalOrNull()?.signum() ?: 0) > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Expense") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    isError = !isTitleValid && title.isNotEmpty(),
                    supportingText = if (!isTitleValid && title.isNotEmpty()) {
                        { Text("Title cannot be blank", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    isError = !isAmountValid && amountText.isNotEmpty(),
                    supportingText = if (!isAmountValid && amountText.isNotEmpty()) {
                        { Text("Enter a valid amount > 0", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountMinor = amountText.toBigDecimalOrNull()
                        ?.movePointRight(2)
                        ?.toLong()
                    if (isTitleValid && (amountMinor != null) && (amountMinor > 0)) {
                        onConfirm(
                            expense.copy(
                                title = title.trim(),
                                amountMinor = amountMinor,
                                category = selectedCategory.name,
                            ),
                        )
                    }
                },
                enabled = isTitleValid && isAmountValid,
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
