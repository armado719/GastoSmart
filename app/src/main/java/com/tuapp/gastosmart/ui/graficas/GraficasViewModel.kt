package com.tuapp.gastosmart.ui.graficas

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import com.tuapp.gastosmart.ui.graficas.charts.BarData
import com.tuapp.gastosmart.ui.graficas.charts.DonutSlice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class GraficasUiState(
    val donutSlices: List<DonutSlice> = emptyList(),
    val monthBars: List<BarData> = emptyList(),
    val totalMonth: Double = 0.0,
    val projectedMonth: Double = 0.0,
    val projectionLabel: String = "",
    val monthLabel: String = "",
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val isLoading: Boolean = true
)

class GraficasViewModel(
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(GraficasUiState())
    val uiState: StateFlow<GraficasUiState> = _uiState.asStateFlow()

    private var allExpenses: List<Expense> = emptyList()

    private val userId: String
        get() = authRepository.getCurrentUser()?.uid ?: ""

    private val categoryColors = mapOf(
        "Alimentación" to Color(0xFFFF6B6B),
        "Alimentacion" to Color(0xFFFF6B6B),
        "Transporte" to Color(0xFF4ECDC4),
        "Entretenimiento" to Color(0xFFFFE66D),
        "Salud" to Color(0xFF95E1D3),
        "Ropa" to Color(0xFFF38181),
        "Educación" to Color(0xFF6C63FF),
        "Educacion" to Color(0xFF6C63FF),
        "Hogar" to Color(0xFFFF9F43),
        "Otros" to Color(0xFFAA8ED6)
    )

    private val defaultColors = listOf(
        Color(0xFF00D4AA), Color(0xFF4FC3F7), Color(0xFFFFB74D),
        Color(0xFFCE93D8), Color(0xFF80CBC4), Color(0xFFF48FB1)
    )

    private val monthNames = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    private val monthNamesShort = listOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    )

    init {
        updateMonthLabel()
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            expenseRepository.getExpenses(userId).collect { expenses ->
                allExpenses = expenses
                processData()
            }
        }
    }

    private fun processData() {
        val cal = Calendar.getInstance()
        val month = _uiState.value.selectedMonth
        val year = _uiState.value.selectedYear

        val monthExpenses = allExpenses.filter { expense ->
            cal.timeInMillis = expense.date
            cal.get(Calendar.MONTH) == month && cal.get(Calendar.YEAR) == year
        }

        val total = monthExpenses.sumOf { it.amount }
        var colorIdx = 0

        val slices = monthExpenses
            .groupBy { it.category }
            .map { (category, expenses) ->
                val color = categoryColors[category] ?: defaultColors[colorIdx++ % defaultColors.size]
                DonutSlice(label = category, value = expenses.sumOf { it.amount }, color = color)
            }
            .sortedByDescending { it.value }

        val bars = (5 downTo 0).map { offset ->
            val c = Calendar.getInstance()
            c.set(year, month, 1)
            c.add(Calendar.MONTH, -offset)
            val m = c.get(Calendar.MONTH)
            val y = c.get(Calendar.YEAR)
            val sum = allExpenses.filter { expense ->
                cal.timeInMillis = expense.date
                cal.get(Calendar.MONTH) == m && cal.get(Calendar.YEAR) == y
            }.sumOf { it.amount }
            BarData(label = monthNamesShort[m], value = sum, highlighted = (m == month && y == year))
        }

        // Projection: only for current month
        val now = Calendar.getInstance()
        val isCurrentMonth = month == now.get(Calendar.MONTH) && year == now.get(Calendar.YEAR)
        val projected: Double
        val projLabel: String
        if (isCurrentMonth && total > 0) {
            val dayOfMonth = now.get(Calendar.DAY_OF_MONTH)
            val daysInMonth = now.getActualMaximum(Calendar.DAY_OF_MONTH)
            val dailyAvg = total / dayOfMonth
            projected = dailyAvg * daysInMonth
            val diff = projected - total
            projLabel = "Proyección: $${"%.0f".format(projected)} (+$${"%.0f".format(diff)} más)"
        } else {
            projected = 0.0
            projLabel = ""
        }

        _uiState.value = _uiState.value.copy(
            donutSlices = slices,
            monthBars = bars,
            totalMonth = total,
            projectedMonth = projected,
            projectionLabel = projLabel,
            isLoading = false
        )
    }

    private fun updateMonthLabel() {
        val state = _uiState.value
        _uiState.value = state.copy(
            monthLabel = "${monthNames[state.selectedMonth]} ${state.selectedYear}"
        )
    }

    fun previousMonth() {
        val cal = Calendar.getInstance()
        cal.set(_uiState.value.selectedYear, _uiState.value.selectedMonth, 1)
        cal.add(Calendar.MONTH, -1)
        _uiState.value = _uiState.value.copy(
            selectedMonth = cal.get(Calendar.MONTH),
            selectedYear = cal.get(Calendar.YEAR)
        )
        updateMonthLabel()
        processData()
    }

    fun nextMonth() {
        val cal = Calendar.getInstance()
        cal.set(_uiState.value.selectedYear, _uiState.value.selectedMonth, 1)
        cal.add(Calendar.MONTH, 1)
        _uiState.value = _uiState.value.copy(
            selectedMonth = cal.get(Calendar.MONTH),
            selectedYear = cal.get(Calendar.YEAR)
        )
        updateMonthLabel()
        processData()
    }
}
