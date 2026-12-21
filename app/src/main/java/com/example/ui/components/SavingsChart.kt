package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.NumberFormatMode
import com.example.data.SavingsDeposit
import com.example.domain.CurrencyFormatter
import com.example.domain.DateUtils
import com.example.ui.theme.MonoFontFamily

private data class ChartPoint(val epochDay: Long, val cumulative: Double)

@Composable
fun CumulativeSavingsChart(
    deposits: List<SavingsDeposit>,
    targetAmount: Double?,
    currencyCode: String,
    formatMode: NumberFormatMode,
    modifier: Modifier = Modifier
) {
    val points = remember(deposits) {
        if (deposits.isEmpty()) emptyList()
        else {
            val grouped = deposits.groupBy { it.dateEpochDay }
                .toSortedMap()
            var running = 0.0
            grouped.map { (day, list) ->
                running += list.sumOf { it.amount.coerceAtLeast(0.0) }
                ChartPoint(day, running)
            }
        }
    }

    if (points.isEmpty()) {
        Text(
            text = "Ajoutez un premier versement pour voir la courbe de progression.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
        return
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val targetColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maxVal = remember(points, targetAmount) {
        val peak = points.maxOfOrNull { it.cumulative } ?: 1.0
        val candidate = if (targetAmount != null && targetAmount > peak && targetAmount <= peak * 3.0) {
            targetAmount
        } else {
            peak * 1.15
        }
        candidate.coerceAtLeast(1.0)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val w = size.width
            val h = size.height
            val padTop = 14f
            val padBottom = 14f
            val padX = 12f
            val usableH = (h - padTop - padBottom).coerceAtLeast(1f)
            val usableW = (w - padX * 2f).coerceAtLeast(1f)

            // Subtle horizontal guide lines
            for (i in 0..3) {
                val y = padTop + usableH * (i / 3f)
                drawLine(
                    color = gridColor.copy(alpha = 0.55f),
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 1.5f
                )
            }

            // Optional target line
            if (targetAmount != null && targetAmount > 0.0 && targetAmount <= maxVal) {
                val yTarget = padTop + usableH * (1f - (targetAmount / maxVal).toFloat())
                drawLine(
                    color = targetColor.copy(alpha = 0.7f),
                    start = Offset(padX, yTarget),
                    end = Offset(w - padX, yTarget),
                    strokeWidth = 3f
                )
            }

            val coords = if (points.size == 1) {
                val y = padTop + usableH * (1f - (points[0].cumulative / maxVal).toFloat().coerceIn(0f, 1f))
                listOf(Offset(padX, padTop + usableH), Offset(w - padX, y))
            } else {
                val minDay = points.first().epochDay
                val span = (points.last().epochDay - minDay).coerceAtLeast(1L).toFloat()
                points.map { p ->
                    val x = padX + usableW * ((p.epochDay - minDay) / span)
                    val y = padTop + usableH * (1f - (p.cumulative / maxVal).toFloat().coerceIn(0f, 1f))
                    Offset(x, y)
                }
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val cx = (prev.x + curr.x) / 2f
                    cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, padTop + usableH)
                lineTo(coords.first().x, padTop + usableH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
                    startY = padTop,
                    endY = padTop + usableH
                )
            )

            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            coords.forEach { pt ->
                drawCircle(color = Color.White, radius = 9f, center = pt)
                drawCircle(color = lineColor, radius = 6f, center = pt)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = DateUtils.formatShort(points.first().epochDay),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = CurrencyFormatter.formatAmount(points.last().cumulative, currencyCode, formatMode),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = DateUtils.formatShort(points.last().epochDay),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
