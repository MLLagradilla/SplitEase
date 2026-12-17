package com.example.splitease.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.splitease.data.Currency
import com.example.splitease.data.ExpenseCategory
import com.example.splitease.data.formatCurrency

data class CategorySpend(
    val category: ExpenseCategory,
    val amountMinor: Long,
    val percentage: Float,
)

@Composable
fun SpendingPieChart(
    categorySpends: List<CategorySpend>,
    totalAmountMinor: Long,
    modifier: Modifier = Modifier,
    currency: Currency = Currency.USD,
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(categorySpends) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800),
        )
    }

    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 36.dp.toPx()
            var startAngle = -90f

            if (categorySpends.isEmpty() || totalAmountMinor <= 0) {
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            } else {
                categorySpends.forEach { spend ->
                    val sweepAngle = (spend.percentage / 100f) * 360f * animationProgress.value
                    drawArc(
                        color = spend.category.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeWidth),
                    )
                    startAngle += sweepAngle
                }
            }
        }

        Text(
            text = formatCurrency(totalAmountMinor, currency),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}
