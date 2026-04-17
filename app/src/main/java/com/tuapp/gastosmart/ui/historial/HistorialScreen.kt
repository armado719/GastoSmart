package com.tuapp.gastosmart.ui.historial

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.tuapp.gastosmart.data.model.Expense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val NavyCardLight = Color(0xFF1A2F50)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

private val categoryColors = mapOf(
    "Comida" to Color(0xFFFF6B6B),
    "Alimentación" to Color(0xFFFF6B6B),
    "Transporte" to Color(0xFF4ECDC4),
    "Ocio" to Color(0xFFFFE66D),
    "Entretenimiento" to Color(0xFFFFE66D),
    "Salud" to Color(0xFF95E1D3),
    "Suscripciones" to Color(0xFFF38181),
    "Ropa" to Color(0xFFF38181),
    "Educación" to Color(0xFF6C63FF),
    "Hogar" to Color(0xFFFF9F43),
    "Otros" to Color(0xFFAA8ED6)
)

@Composable
fun HistorialScreen(vm: HistorialViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Historial", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = vm::onSearchQuery,
            placeholder = { Text("Buscar gastos...", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentTeal,
                unfocusedBorderColor = NavyCardLight,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = AccentTeal,
                focusedContainerColor = NavyCard,
                unfocusedContainerColor = NavyCard
            )
        )

        // Category filter chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(vm.categories) { cat ->
                val selected = state.selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) AccentTeal else NavyCard)
                        .border(1.dp, if (selected) AccentTeal else NavyCardLight, RoundedCornerShape(20.dp))
                        .clickable { vm.onCategorySelected(cat) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) Color(0xFF0A1628) else TextSecondary
                    )
                }
            }
        }

        // Month filter chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(vm.monthNames.indices.toList()) { idx ->
                val selected = state.selectedMonth == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) Color(0xFF1A2F50) else Color.Transparent)
                        .border(1.dp, if (selected) AccentTeal else NavyCardLight, RoundedCornerShape(20.dp))
                        .clickable { vm.onMonthSelected(idx) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = vm.monthNames[idx],
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) AccentTeal else TextSecondary
                    )
                }
            }
        }

        // Results count
        Text(
            "${state.filtered.size} resultado${if (state.filtered.size != 1) "s" else ""}",
            fontSize = 12.sp,
            color = TextSecondary
        )

        if (state.filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Sin resultados", color = TextSecondary, fontSize = 15.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.filtered, key = { it.id }) { expense ->
                    ExpenseHistorialItem(expense)
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun ExpenseHistorialItem(expense: Expense) {
    val color = categoryColors[expense.category] ?: Color(0xFFAA8ED6)
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX")).format(Date(expense.date))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Column {
                    Text(expense.description, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Text("${expense.category} · $dateStr", fontSize = 11.sp, color = TextSecondary)
                }
            }
            Text(
                "-$${"%.2f".format(expense.amount)}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF6B6B)
            )
        }
    }
}
