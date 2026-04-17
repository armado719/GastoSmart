package com.tuapp.gastosmart.ui.graficas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.ui.platform.LocalContext
import com.tuapp.gastosmart.services.PdfExporter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.gastosmart.ui.graficas.charts.BarChart
import com.tuapp.gastosmart.ui.graficas.charts.BarData
import com.tuapp.gastosmart.ui.graficas.charts.DonutChart
import com.tuapp.gastosmart.ui.graficas.charts.DonutSlice

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val NavyCardLight = Color(0xFF1A2F50)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

@Composable
fun GraficasScreen(
    vm: GraficasViewModel = viewModel(),
    onNavigateToExport: (Int, Int, Double) -> Unit = { _, _, _ -> }
) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Mis Gráficas", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (state.totalMonth > 0) {
                IconButton(onClick = {
                    PdfExporter.exportMonthlyReport(
                        context,
                        emptyList(),
                        state.selectedMonth,
                        state.selectedYear,
                        0.0
                    )
                }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Exportar PDF", tint = AccentTeal)
                }
            }
        }

        MonthSelectorCard(
            monthLabel = state.monthLabel,
            onPrevious = vm::previousMonth,
            onNext = vm::nextMonth
        )

        SummaryCard(total = state.totalMonth)

        if (state.projectionLabel.isNotEmpty()) {
            ProjectionCard(projected = state.projectedMonth, label = state.projectionLabel)
        }

        if (state.donutSlices.isNotEmpty()) {
            DonutCard(slices = state.donutSlices, total = state.totalMonth)
        } else {
            EmptyCard(message = "Sin gastos registrados en este mes")
        }

        BarCard(bars = state.monthBars)

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun MonthSelectorCard(monthLabel: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Mes anterior", tint = AccentTeal)
            }
            Text(text = monthLabel, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            IconButton(onClick = onNext) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Mes siguiente", tint = AccentTeal)
            }
        }
    }
}

@Composable
private fun SummaryCard(total: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Total gastado", fontSize = 13.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$${"%.2f".format(total)}",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AccentTeal
            )
        }
    }
}

@Composable
private fun DonutCard(slices: List<DonutSlice>, total: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Distribución por categoría",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            DonutChart(
                slices = slices,
                size = 230.dp,
                strokeWidth = 38.dp,
                centerText = "Gastos"
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                slices.forEach { slice ->
                    val pct = if (total > 0) (slice.value / total * 100).toInt() else 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(slice.color)
                            )
                            Text(text = slice.label, fontSize = 13.sp, color = TextSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "$pct%",
                                fontSize = 13.sp,
                                color = slice.color,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$${"%.2f".format(slice.value)}",
                                fontSize = 13.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarCard(bars: List<BarData>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Últimos 6 meses",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            BarChart(
                bars = bars,
                highlightColor = AccentTeal,
                baseColor = NavyCardLight
            )
        }
    }
}

@Composable
private fun ProjectionCard(projected: Double, label: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Proyección del mes", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                Text(label, fontSize = 12.sp, color = Color(0xFFFFB74D))
            }
            Text(
                "$${"%.0f".format(projected)}",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFFB74D)
            )
        }
    }
}

@Composable
private fun EmptyCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = message, color = TextSecondary, fontSize = 14.sp)
        }
    }
}
