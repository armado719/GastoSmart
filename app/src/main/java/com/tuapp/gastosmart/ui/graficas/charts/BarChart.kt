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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class BarData(val label: String, val value: Double, val highlighted: Boolean = false)

@Composable
fun BarChart(
    bars: List<BarData>,
    modifier: Modifier = Modifier,
    highlightColor: Color = Color(0xFF00D4AA),
    baseColor: Color = Color(0xFF1E3D5C)
) {
    val textMeasurer = rememberTextMeasurer()
    val maxValue = bars.maxOfOrNull { it.value }?.takeIf { it > 0 } ?: 1.0

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val labelHeight = 22.dp.toPx()
        val valueHeight = 20.dp.toPx()
        val chartHeight = size.height - labelHeight - valueHeight
        val barWidth = (size.width / bars.size) * 0.55f
        val gap = (size.width / bars.size) * 0.45f / 2f

        bars.forEachIndexed { index, bar ->
            val barHeight = (bar.value / maxValue * chartHeight).toFloat().coerceAtLeast(4.dp.toPx())
            val x = index * (size.width / bars.size) + gap
            val y = valueHeight + chartHeight - barHeight

            drawRoundRect(
                color = if (bar.highlighted) highlightColor else baseColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx())
            )

            if (bar.value > 0) {
                val valText = if (bar.value >= 1000) "$${(bar.value / 1000).toInt()}k" else "$${bar.value.toInt()}"
                val valLayout = textMeasurer.measure(
                    valText, TextStyle(
                        fontSize = 9.sp,
                        fontWeight = if (bar.highlighted) FontWeight.Bold else FontWeight.Normal,
                        color = if (bar.highlighted) highlightColor else Color(0xFF8BA7C0)
                    )
                )
                drawText(
                    valLayout,
                    topLeft = Offset(
                        x = x + barWidth / 2 - valLayout.size.width / 2,
                        y = y - valLayout.size.height - 2.dp.toPx()
                    )
                )
            }

            val labelLayout = textMeasurer.measure(
                bar.label, TextStyle(
                    fontSize = 10.sp,
                    fontWeight = if (bar.highlighted) FontWeight.Bold else FontWeight.Normal,
                    color = if (bar.highlighted) highlightColor else Color(0xFF8BA7C0)
                )
            )
            drawText(
                labelLayout,
                topLeft = Offset(
                    x = x + barWidth / 2 - labelLayout.size.width / 2,
                    y = valueHeight + chartHeight + 4.dp.toPx()
                )
            )
        }
    }
}
