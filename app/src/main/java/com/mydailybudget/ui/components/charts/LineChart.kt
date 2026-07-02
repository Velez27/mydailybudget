package com.mydailybudget.ui.components.charts

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mydailybudget.R
import com.mydailybudget.ui.theme.ExpenseRed
import com.mydailybudget.ui.theme.IncomeGreen
import com.mydailybudget.util.toCurrency
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class DailyAmount(
    val date: LocalDate,
    val income: Double,
    val expense: Double
)

@Composable
fun LineChart(
    data: List<DailyAmount>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = TextStyle(color = labelColor, fontSize = 10.sp)
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM") }

    var animationPlayed by remember(data) { mutableStateOf(false) }
    LaunchedEffect(data) { animationPlayed = true }
    val entranceProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "lineChartEntrance"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(entranceProgress)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(color = IncomeGreen, radius = size.minDimension / 2)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.income), style = MaterialTheme.typography.labelMedium, color = IncomeGreen)
            Spacer(modifier = Modifier.width(20.dp))
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(color = ExpenseRed, radius = size.minDimension / 2)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.expenses), style = MaterialTheme.typography.labelMedium, color = ExpenseRed)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            if (data.isEmpty()) return@Canvas

            val paddingLeft = 60f
            val paddingRight = 16f
            val paddingTop = 16f
            val paddingBottom = 40f
            val chartWidth = size.width - paddingLeft - paddingRight
            val chartHeight = size.height - paddingTop - paddingBottom

            val maxValue = data.maxOf { maxOf(it.income, it.expense) }.coerceAtLeast(100.0)
            val gridLines = 4

            // Grid lines + Y labels
            for (i in 0..gridLines) {
                val y = paddingTop + chartHeight * (1f - i.toFloat() / gridLines)
                val value = maxValue * i / gridLines
                drawLine(
                    color = gridColor,
                    start = Offset(paddingLeft, y),
                    end = Offset(size.width - paddingRight, y),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
                val label = textMeasurer.measure(value.toCurrency(), labelStyle)
                drawText(label, topLeft = Offset(paddingLeft - label.size.width - 6f, y - label.size.height / 2f))
            }

            if (data.size == 1) {
                val x = paddingLeft + chartWidth / 2
                val yIncome = paddingTop + chartHeight * (1f - (data[0].income / maxValue).toFloat())
                val yExpense = paddingTop + chartHeight * (1f - (data[0].expense / maxValue).toFloat())
                drawCircle(IncomeGreen, 6f, Offset(x, yIncome))
                drawCircle(ExpenseRed, 6f, Offset(x, yExpense))
                return@Canvas
            }

            // Draw lines
            fun plotLine(values: List<Double>, color: Color) {
                val path = Path()
                values.forEachIndexed { i, value ->
                    val x = paddingLeft + chartWidth * i / (data.size - 1).toFloat()
                    val y = paddingTop + chartHeight * (1f - (value / maxValue).toFloat())
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            }

            plotLine(data.map { it.income }, IncomeGreen)
            plotLine(data.map { it.expense }, ExpenseRed)

            // X labels
            val labelCount = minOf(data.size, 5)
            val step = if (data.size <= labelCount) 1 else (data.size - 1) / (labelCount - 1)
            for (i in 0 until data.size step step.coerceAtLeast(1)) {
                val x = paddingLeft + chartWidth * i / (data.size - 1).toFloat()
                val label = textMeasurer.measure(data[i].date.format(dateFormatter), labelStyle)
                drawText(label, topLeft = Offset(x - label.size.width / 2f, size.height - paddingBottom + 8f))
            }
        }
    }
}
