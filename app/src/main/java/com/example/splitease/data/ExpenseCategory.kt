package com.example.splitease.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ExpenseCategory(
    val displayName: String,
    val icon: ImageVector,
    val color: Color,
) {
    FOOD("Food", Icons.Default.Fastfood, Color(0xFFFF9800)),
    TRANSPORT("Transport", Icons.Default.DirectionsBus, Color(0xFF2196F3)),
    BILLS("Bills", Icons.Default.Receipt, Color(0xFFF44336)),
    SHOPPING("Shopping", Icons.Default.ShoppingBag, Color(0xFF9C27B0)),
    ENTERTAINMENT("Entertainment", Icons.Default.Movie, Color(0xFF4CAF50)),
    OTHER("Other", Icons.Default.Category, Color(0xFF607D8B));

    companion object {
        fun fromString(name: String): ExpenseCategory {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: OTHER
        }
    }
}
