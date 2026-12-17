package com.example.splitease.ui.components

import androidx.compose.foundation.layout.Column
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

@Composable
fun SetLimitDialog(
    currentLimitMinor: Long,
    onDismiss: () -> Unit,
    onConfirm: (newLimitMinor: Long) -> Unit,
) {
    var limitText by remember { mutableStateOf((currentLimitMinor / 100.0).toString()) }
    val isValid = (limitText.toBigDecimalOrNull()?.signum() ?: 0) > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Monthly Spending Limit") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text("Monthly Limit Amount") },
                    isError = !isValid && limitText.isNotEmpty(),
                    supportingText = if (!isValid && limitText.isNotEmpty()) {
                        { Text("Please enter a valid amount > 0", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limitMinor = limitText.toBigDecimalOrNull()
                        ?.movePointRight(2)
                        ?.toLong()
                    if ((limitMinor != null) && (limitMinor > 0)) {
                        onConfirm(limitMinor)
                    }
                },
                enabled = isValid,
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
