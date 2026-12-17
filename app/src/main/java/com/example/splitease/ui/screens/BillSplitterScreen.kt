package com.example.splitease.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.splitease.ExpenseViewModel
import com.example.splitease.data.ExpenseCategory
import com.example.splitease.data.formatCurrency

private enum class SplitMode {
    EQUAL, CUSTOM
}

@Composable
fun BillSplitterScreen(viewModel: ExpenseViewModel) {
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()

    var totalAmountText by remember { mutableStateOf("") }
    var numberOfPeople by remember { mutableIntStateOf(2) }
    var selectedMode by remember { mutableStateOf(SplitMode.EQUAL) }
    var savedMessage by remember { mutableStateOf<String?>(null) }

    val customPeopleNames = remember { mutableStateListOf("Person 1", "Person 2") }
    val customPeopleAmounts = remember { mutableStateListOf("", "") }

    val totalAmountMinor = totalAmountText.toBigDecimalOrNull()
        ?.movePointRight(2)
        ?.toLong() ?: 0L

    val perPersonEqualMinor = if (numberOfPeople > 0 && totalAmountMinor > 0) {
        totalAmountMinor / numberOfPeople
    } else 0L

    val totalCustomAssignedMinor = customPeopleAmounts.sumOf {
        it.toBigDecimalOrNull()?.movePointRight(2)?.toLong() ?: 0L
    }
    val remainingCustomMinor = totalAmountMinor - totalCustomAssignedMinor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Bill Splitter", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = totalAmountText,
            onValueChange = {
                totalAmountText = it
                savedMessage = null
            },
            label = { Text("Total Bill Amount (${selectedCurrency.symbol})") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedMode == SplitMode.EQUAL,
                onClick = { selectedMode = SplitMode.EQUAL },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) {
                Text("Equal Split")
            }
            SegmentedButton(
                selected = selectedMode == SplitMode.CUSTOM,
                onClick = { selectedMode = SplitMode.CUSTOM },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) {
                Text("Custom Split")
            }
        }

        if (selectedMode == SplitMode.EQUAL) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("People:", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = { if (numberOfPeople > 1) numberOfPeople-- },
                    enabled = numberOfPeople > 1,
                ) {
                    Text("-")
                }
                Text(numberOfPeople.toString(), style = MaterialTheme.typography.titleLarge)
                OutlinedButton(onClick = { numberOfPeople++ }) {
                    Text("+")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Per Person Share", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        formatCurrency(perPersonEqualMinor, selectedCurrency),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            if (perPersonEqualMinor > 0) {
                Button(
                    onClick = {
                        viewModel.addExpense("Split Bill (My Share)", perPersonEqualMinor, ExpenseCategory.FOOD)
                        savedMessage = "My share (${formatCurrency(perPersonEqualMinor, selectedCurrency)}) added to expenses!"
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save My Share to Expenses")
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("People Breakdown", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = {
                    val nextIndex = customPeopleNames.size + 1
                    customPeopleNames.add("Person $nextIndex")
                    customPeopleAmounts.add("")
                }) {
                    Text("+ Add Person")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        remainingCustomMinor == 0L && totalAmountMinor > 0 -> MaterialTheme.colorScheme.primaryContainer
                        remainingCustomMinor < 0L -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Assigned: ${formatCurrency(totalCustomAssignedMinor, selectedCurrency)} / ${formatCurrency(totalAmountMinor, selectedCurrency)}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = when {
                            remainingCustomMinor > 0 -> "Remaining balance: ${formatCurrency(remainingCustomMinor, selectedCurrency)}"
                            remainingCustomMinor < 0 -> "Over-assigned by: ${formatCurrency(-remainingCustomMinor, selectedCurrency)}"
                            else -> "Split balanced!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(customPeopleNames) { index, name ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { customPeopleNames[index] = it },
                            label = { Text("Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = customPeopleAmounts.getOrElse(index) { "" },
                            onValueChange = {
                                if (index < customPeopleAmounts.size) {
                                    customPeopleAmounts[index] = it
                                }
                            },
                            label = { Text("Amount (${selectedCurrency.symbol})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (savedMessage != null) {
            Text(
                savedMessage!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
