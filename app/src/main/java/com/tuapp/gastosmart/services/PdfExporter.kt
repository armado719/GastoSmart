package com.tuapp.gastosmart.services

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.tuapp.gastosmart.data.model.Expense
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private val titlePaint = Paint().apply {
        color = Color.parseColor("#00D4AA")
        textSize = 22f
        isFakeBoldText = true
    }
    private val headerPaint = Paint().apply {
        color = Color.parseColor("#E8F4FD")
        textSize = 14f
        isFakeBoldText = true
    }
    private val bodyPaint = Paint().apply {
        color = Color.parseColor("#8BA7C0")
        textSize = 12f
    }
    private val amountPaint = Paint().apply {
        color = Color.parseColor("#FF6B6B")
        textSize = 12f
        isFakeBoldText = true
    }
    private val linePaint = Paint().apply {
        color = Color.parseColor("#1A2F50")
        strokeWidth = 1f
    }
    private val bgPaint = Paint().apply {
        color = Color.parseColor("#0A1628")
    }
    private val cardPaint = Paint().apply {
        color = Color.parseColor("#112240")
    }

    fun exportMonthlyReport(
        context: Context,
        expenses: List<Expense>,
        month: Int,
        year: Int,
        totalIncome: Double
    ) {
        val monthNames = listOf("Enero","Febrero","Marzo","Abril","Mayo","Junio",
            "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Background
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        var y = 40f
        val margin = 40f
        val width = 595f - margin * 2

        // Title
        canvas.drawText("GastoSmart", margin, y, titlePaint)
        y += 28f
        canvas.drawText("Reporte mensual — ${monthNames[month]} $year", margin, y, headerPaint)
        y += 10f
        canvas.drawLine(margin, y, 595f - margin, y, linePaint)
        y += 20f

        // Summary card
        val totalExpenses = expenses.sumOf { it.amount }
        val balance = totalIncome - totalExpenses

        canvas.drawRoundRect(margin, y, 595f - margin, y + 80f, 8f, 8f, cardPaint)
        canvas.drawText("Resumen del mes", margin + 14f, y + 20f, headerPaint)

        val col1 = margin + 14f
        val col2 = margin + width / 3 + 14f
        val col3 = margin + width * 2 / 3 + 14f

        bodyPaint.color = Color.parseColor("#8BA7C0")
        canvas.drawText("Ingresos", col1, y + 42f, bodyPaint)
        canvas.drawText("Gastos", col2, y + 42f, bodyPaint)
        canvas.drawText("Balance", col3, y + 42f, bodyPaint)

        val incomePaint = Paint(titlePaint).apply { textSize = 14f; color = Color.parseColor("#00D4AA") }
        val expPaint = Paint(titlePaint).apply { textSize = 14f; color = Color.parseColor("#FF6B6B") }
        val balPaint = Paint(titlePaint).apply {
            textSize = 14f
            color = if (balance >= 0) Color.parseColor("#00D4AA") else Color.parseColor("#FF6B6B")
        }
        canvas.drawText("$${"%.2f".format(totalIncome)}", col1, y + 62f, incomePaint)
        canvas.drawText("$${"%.2f".format(totalExpenses)}", col2, y + 62f, expPaint)
        canvas.drawText("${if (balance >= 0) "+" else ""}$${"%.2f".format(balance)}", col3, y + 62f, balPaint)
        y += 96f

        // Category breakdown
        canvas.drawText("Gastos por categoría", margin, y, headerPaint)
        y += 16f

        val byCategory = expenses.groupBy { it.category }
            .mapValues { (_, v) -> v.sumOf { it.amount } }
            .entries.sortedByDescending { it.value }

        byCategory.forEach { (cat, total) ->
            if (y > 780f) return@forEach
            canvas.drawRoundRect(margin, y, 595f - margin, y + 28f, 4f, 4f, cardPaint)
            canvas.drawText(cat, margin + 12f, y + 18f, bodyPaint.apply { color = Color.parseColor("#E8F4FD") })
            val amtText = "-$${"%.2f".format(total)}"
            canvas.drawText(amtText, 595f - margin - 12f - amountPaint.measureText(amtText), y + 18f, amountPaint)
            y += 34f
        }

        y += 10f
        canvas.drawLine(margin, y, 595f - margin, y, linePaint)
        y += 18f

        // Expense list header
        if (y < 720f) {
            canvas.drawText("Detalle de gastos", margin, y, headerPaint)
            y += 16f

            val dateFormat = SimpleDateFormat("dd/MM", Locale("es", "MX"))
            expenses.sortedByDescending { it.date }.take(30).forEach { expense ->
                if (y > 800f) return@forEach
                val dateStr = dateFormat.format(Date(expense.date))
                canvas.drawText("$dateStr  ${expense.description}", margin, y, bodyPaint.apply { color = Color.parseColor("#8BA7C0") })
                val amtStr = "-$${"%.2f".format(expense.amount)}"
                canvas.drawText(amtStr, 595f - margin - amountPaint.measureText(amtStr), y, amountPaint)
                y += 18f
            }
        }

        // Footer
        canvas.drawText(
            "Generado por GastoSmart · ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}",
            margin, 820f,
            bodyPaint.apply { textSize = 9f; color = Color.parseColor("#8BA7C0") }
        )

        document.finishPage(page)

        val fileName = "GastoSmart_${monthNames[month]}_$year.pdf"
        val file = File(context.cacheDir, fileName)
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte GastoSmart — ${monthNames[month]} $year")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir reporte PDF"))
    }
}
