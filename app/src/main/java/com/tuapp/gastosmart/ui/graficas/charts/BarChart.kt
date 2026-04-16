package com.tuapp.gastosmart.ui.graficas.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class BarData(val label: String, val value: Double, val highlighted: Boolean = false)

@Composable
fun BarChart(
    bars: List<BarData>,
    modifier: Modifier = Modifier,
    highlightColor: Color = Color(0xFF6650A4),
    baseColor: Color = Color(0xFFC4B5FD)
) {
    val textMeasurer = rememberTextMeasurer()
    val maxValue = bars.maxOfOrNull { it.value }?.takeIf { it > 0 } ?: 1.0

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val labelHeight = 20.dp.toPx()
        val chartHeight = size.height - labelHeight
        val barWidth = (size.width / bars.size) * 0.6f
        val gap = (size.width / bars.size) * 0.4f / 2f

        bars.forEachIndexed { index, bar ->
            val barHeight = (bar.value / maxValue * chartHeight).toFloat()
            val x = index * (size.width / bars.size) + gap
            val y = chartHeight - barHeight

            drawRoundRect(
                color = if (bar.highlighted) highlightColor else baseColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4.dp.toPx())
            )

            val textLayout = textMeasurer.measure(
                text = bar.label,
                style = TextStyle(fontSize = 10.sp)
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(
                    x = x + barWidth / 2 - textLayout.size.width / 2,
                    y = chartHeight + 4.dp.toPx()
                )
            )
        }
    }
}
