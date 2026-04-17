package com.tuapp.gastosmart.ui.graficas.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

data class DonutSlice(val label: String, val value: Double, val color: Color)

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    size: Dp = 230.dp,
    strokeWidth: Dp = 38.dp,
    centerText: String = ""
) {
    val textMeasurer = rememberTextMeasurer()
    val total = slices.sumOf { it.value }.takeIf { it > 0 } ?: 1.0
    val gap = if (slices.size > 1) 3f else 0f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx())
            val diameter = this.size.minDimension - strokeWidth.toPx()
            val topLeft = Offset((this.size.width - diameter) / 2f, (this.size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val labelRadius = diameter / 2f + strokeWidth.toPx() + 14.dp.toPx()

            var startAngle = -90f
            slices.forEach { slice ->
                val sweepAngle = (slice.value / total * 360.0).toFloat() - gap
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )

                val pct = (slice.value / total * 100).toInt()
                if (pct >= 8) {
                    val midAngleDeg = startAngle + sweepAngle / 2f
                    val midAngleRad = Math.toRadians(midAngleDeg.toDouble())
                    val labelX = this.size.width / 2f + (labelRadius * cos(midAngleRad)).toFloat()
                    val labelY = this.size.height / 2f + (labelRadius * sin(midAngleRad)).toFloat()
                    val text = "$pct%"
                    val layout = textMeasurer.measure(
                        text, TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = slice.color)
                    )
                    drawText(
                        layout,
                        topLeft = Offset(labelX - layout.size.width / 2f, labelY - layout.size.height / 2f)
                    )
                }

                startAngle += sweepAngle + gap
            }
        }

        if (centerText.isNotEmpty()) {
            Text(
                text = centerText,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF8BA7C0)
                )
            )
        }
    }
}
