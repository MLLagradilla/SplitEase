package com.example.splitease.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Expenses : Screen("expenses", "Expenses", Icons.AutoMirrored.Filled.ReceiptLong)
    data object Splitter : Screen("splitter", "Splitter", Icons.AutoMirrored.Filled.CallSplit)
    data object Analytics : Screen("analytics", "Analytics", Icons.Default.PieChart)
}
