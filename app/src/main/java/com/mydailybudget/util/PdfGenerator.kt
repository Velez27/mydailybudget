package com.mydailybudget.util

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.mydailybudget.R
import com.mydailybudget.data.local.entity.TransactionWithCategory
import com.mydailybudget.domain.model.TransactionType
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class PdfGenerator(private val context: Context) {

    private val pageWidth = 595
    private val pageHeight = 842
    private val margin = 40f

    private val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true; isAntiAlias = true }
    private val subtitlePaint = Paint().apply { textSize = 13f; isAntiAlias = true }
    private val headerPaint = Paint().apply { textSize = 10f; isFakeBoldText = true; isAntiAlias = true }
    private val bodyPaint = Paint().apply { textSize = 9.5f; isAntiAlias = true }
    private val linePaint = Paint().apply { strokeWidth = 0.5f; color = android.graphics.Color.LTGRAY }
    private val greenPaint = Paint().apply { textSize = 12f; isFakeBoldText = true; isAntiAlias = true; color = android.graphics.Color.parseColor("#10B981") }
    private val redPaint = Paint().apply { textSize = 12f; isFakeBoldText = true; isAntiAlias = true; color = android.graphics.Color.parseColor("#EF4444") }

    fun generate(
        transactions: List<TransactionWithCategory>,
        startDate: LocalDate,
        endDate: LocalDate,
        totalIncome: Double,
        totalExpenses: Double
    ): File {
        val document = PdfDocument()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val periodFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
        val sorted = transactions.sortedByDescending { it.transaction.date }

        val strTitle = context.getString(R.string.app_name)
        val strIncome = context.getString(R.string.pdf_income)
        val strExpenses = context.getString(R.string.pdf_expenses)
        val strColDate = context.getString(R.string.pdf_col_date)
        val strColCategory = context.getString(R.string.pdf_col_category)
        val strColDescription = context.getString(R.string.pdf_col_description)
        val strColAmount = context.getString(R.string.pdf_col_amount)
        val strFooter = context.getString(R.string.pdf_footer, sorted.size)

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas
        var y = margin

        // Header
        canvas.drawText(strTitle, margin, y + 18f, titlePaint)
        y += 30f
        canvas.drawText("${startDate.format(periodFormatter)} — ${endDate.format(periodFormatter)}", margin, y + 13f, subtitlePaint)
        y += 28f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 20f

        // Summary
        bodyPaint.isFakeBoldText = true
        canvas.drawText("$strIncome:", margin, y + 12f, bodyPaint)
        canvas.drawText(totalIncome.toCurrency(), margin + 200f, y + 12f, greenPaint)
        y += 18f
        canvas.drawText("$strExpenses:", margin, y + 12f, bodyPaint)
        canvas.drawText(totalExpenses.toCurrency(), margin + 200f, y + 12f, redPaint)
        y += 18f
        val balance = totalIncome - totalExpenses
        canvas.drawText("Balance:", margin, y + 12f, bodyPaint)
        canvas.drawText(balance.toCurrency(), margin + 200f, y + 12f, if (balance >= 0) greenPaint else redPaint)
        bodyPaint.isFakeBoldText = false
        y += 28f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 20f

        // Table
        val colDate = margin
        val colCategory = margin + 75f
        val colDescription = margin + 185f
        val colAmount = margin + 400f

        fun drawTableHeader(c: android.graphics.Canvas, startY: Float): Float {
            var hy = startY
            c.drawText(strColDate, colDate, hy + 10f, headerPaint)
            c.drawText(strColCategory, colCategory, hy + 10f, headerPaint)
            c.drawText(strColDescription, colDescription, hy + 10f, headerPaint)
            c.drawText(strColAmount, colAmount, hy + 10f, headerPaint)
            hy += 16f
            c.drawLine(margin, hy, pageWidth - margin, hy, linePaint)
            hy += 8f
            return hy
        }

        y = drawTableHeader(canvas, y)

        val rowLinePaint = Paint().apply { strokeWidth = 0.3f; color = android.graphics.Color.parseColor("#E0E0E0") }

        for (txn in sorted) {
            if (y + 18f > pageHeight - margin) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = margin
                y = drawTableHeader(canvas, y)
            }

            val t = txn.transaction
            val dateStr = dateFormat.format(Date(t.date))
            val category = txn.category.name
            val desc = t.description.ifEmpty { "-" }
            val prefix = if (t.type == TransactionType.INCOME) "+" else "-"
            val amountStr = "$prefix${t.amount.toCurrency()}"

            canvas.drawText(dateStr, colDate, y + 10f, bodyPaint)
            canvas.drawText(truncate(category, 18), colCategory, y + 10f, bodyPaint)
            canvas.drawText(truncate(desc, 30), colDescription, y + 10f, bodyPaint)

            val amountPaint = Paint(bodyPaint).apply {
                color = if (t.type == TransactionType.INCOME)
                    android.graphics.Color.parseColor("#10B981")
                else android.graphics.Color.parseColor("#EF4444")
            }
            canvas.drawText(amountStr, colAmount, y + 10f, amountPaint)

            y += 16f
            canvas.drawLine(margin, y, pageWidth - margin, y, rowLinePaint)
            y += 4f
        }

        // Footer
        if (y + 30f < pageHeight - margin) {
            y += 20f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 14f
            val footerPaint = Paint().apply { textSize = 8f; isAntiAlias = true; color = android.graphics.Color.GRAY }
            canvas.drawText(strFooter, margin, y + 8f, footerPaint)
        }

        document.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports")
        reportsDir.mkdirs()
        val file = File(reportsDir, "MyDailyBudget_Report.pdf")
        document.writeTo(FileOutputStream(file))
        document.close()
        return file
    }

    private fun truncate(text: String, maxLen: Int): String =
        if (text.length <= maxLen) text else text.take(maxLen - 1) + "…"
}
