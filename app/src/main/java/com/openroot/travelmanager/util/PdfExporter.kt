package com.openroot.travelmanager.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.openroot.travelmanager.R
import com.openroot.travelmanager.model.TripSummary
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

/** Creates a native Android PDF report without relying on browser download APIs. */
object PdfExporter {
    fun buildPdf(context: Context, summary: TripSummary): ByteArray {
        val document = PdfDocument()
        val writer = ReportWriter(context, document, summary)
        writer.render()
        val output = ByteArrayOutputStream()
        document.writeTo(output)
        document.close()
        return output.toByteArray()
    }

    private class ReportWriter(
        private val context: Context,
        private val document: PdfDocument,
        private val summary: TripSummary
    ) {
        private val pageWidth = 595
        private val pageHeight = 842
        private val margin = 42f
        private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(38, 44, 53)
            textSize = 10.5f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        private val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(16, 19, 25)
            textSize = 10.5f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        private val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(105, 112, 124)
            textSize = 8.5f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(219, 223, 229)
            strokeWidth = 1f
        }
        private var pageNumber = 0
        private var page: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var y = 0f

        fun render() {
            startPage(firstPage = true)
            writeText("TRIP: ${summary.tripName}", boldPaint, 13f, topGap = 8f)
            writeText("Generated ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN")).format(Date())}", mutedPaint, 5f)
            drawRule(12f)

            section("EXPENSE HISTORY", "${summary.expenses.size} entries")
            if (summary.expenses.isEmpty()) {
                writeText("No expenses recorded.", bodyPaint, 8f)
            } else {
                summary.expenses.forEachIndexed { index, expense ->
                    ensureSpace(108f)
                    val top = y
                    val box = RectF(margin, top, pageWidth - margin, top + 5f)
                    canvas?.drawRect(box, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(65, 105, 225) })
                    y += 14f
                    writeText("${index + 1}. ${expense.title}", boldPaint, 3f)
                    writeText("${expense.details.ifBlank { "No details" }}   ·   ${money(expense.amount)}", bodyPaint, 4f)
                    val paid = expense.paidBy.entries.joinToString("  |  ") { "${it.key}: ${money(it.value)}" }
                    writeWrapped("Paid by: ${paid.ifBlank { "—" }}", bodyPaint, 3f)
                    val split = expense.distribution.entries.joinToString("  |  ") { "${it.key}: ${money(it.value)}" }
                    writeWrapped("Split: ${split.ifBlank { "—" }}", bodyPaint, 5f)
                    drawRule(7f)
                }
            }

            section("NET CONTRIBUTIONS")
            if (summary.contributions.isEmpty()) {
                writeText("No member balances available.", bodyPaint, 8f)
            } else {
                summary.contributions.forEach { person ->
                    ensureSpace(32f)
                    writeText(person.person, boldPaint, 2f)
                    writeText("Paid ${money(person.paid)}     Should pay ${money(person.shouldPay)}     Net ${signedMoney(person.netBalance)}", bodyPaint, 4f)
                    drawRule(5f)
                }
            }

            section("SETTLEMENTS")
            if (summary.settlements.isEmpty()) {
                writeText("All settled up.", bodyPaint, 8f)
            } else {
                summary.settlements.forEach { settlement ->
                    ensureSpace(26f)
                    writeText("${settlement.from}  →  ${settlement.to}     ${money(settlement.amount)}", boldPaint, 6f)
                }
            }
            ensureSpace(52f)
            drawRule(12f)
            writeText("TOTAL EXPENSE: ${money(summary.totalExpense)}", boldPaint, 14f, topGap = 8f)
            finishPage()
        }

        private fun startPage(firstPage: Boolean) {
            pageNumber += 1
            val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = document.startPage(info)
            canvas = page?.canvas
            canvas?.drawColor(android.graphics.Color.WHITE)
            y = margin

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.BLACK
                style = Paint.Style.FILL
            }
            canvas?.drawRect(0f, 0f, pageWidth.toFloat(), 76f, headerPaint)
            runCatching {
                val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.company_icon)
                if (bitmap != null) {
                    val dest = RectF(margin, 15f, margin + 46f, 61f)
                    canvas?.drawBitmap(bitmap, null, dest, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                    bitmap.recycle()
                }
            }
            val white = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = if (firstPage) 19f else 15f
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
            }
            canvas?.drawText("Openroot Systems", margin + 58f, 36f, white)
            val subtitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.LTGRAY
                textSize = 9f
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }
            canvas?.drawText("TRAVEL EXPENSE MANAGER  ·  EXPENSE REPORT", margin + 58f, 54f, subtitle)
            y = 98f
        }

        private fun section(title: String, meta: String = "") {
            ensureSpace(40f)
            val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(16, 19, 25)
                textSize = 9f
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
                letterSpacing = 0.06f
            }
            canvas?.drawText(title, margin, y + 10f, label)
            if (meta.isNotBlank()) {
                val mp = mutedPaint
                canvas?.drawText(meta, pageWidth - margin - mp.measureText(meta), y + 10f, mp)
            }
            y += 20f
            drawRule(9f)
        }

        private fun writeText(text: String, paint: Paint, gapAfter: Float, topGap: Float = 0f) {
            y += topGap
            ensureSpace(paint.textSize + gapAfter + 2f)
            canvas?.drawText(text, margin, y + paint.textSize, paint)
            y += paint.textSize + gapAfter
        }

        private fun writeWrapped(text: String, paint: Paint, gapAfter: Float) {
            val available = pageWidth - margin * 2
            val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
            var line = ""
            words.forEach { word ->
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) <= available) {
                    line = candidate
                } else {
                    ensureSpace(paint.textSize + 4f)
                    canvas?.drawText(line, margin, y + paint.textSize, paint)
                    y += paint.textSize + 3f
                    line = word
                }
            }
            if (line.isNotEmpty()) {
                ensureSpace(paint.textSize + gapAfter + 2f)
                canvas?.drawText(line, margin, y + paint.textSize, paint)
                y += paint.textSize + gapAfter
            }
        }

        private fun drawRule(gapAfter: Float) {
            ensureSpace(8f)
            canvas?.drawLine(margin, y + 2f, pageWidth - margin, y + 2f, linePaint)
            y += gapAfter
        }

        private fun ensureSpace(required: Float) {
            if (y + required <= pageHeight - 48f) return
            finishPage()
            startPage(firstPage = false)
        }

        private fun finishPage() {
            val current = page ?: return
            val footer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(115, 121, 132)
                textSize = 8f
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }
            canvas?.drawLine(margin, pageHeight - 34f, pageWidth - margin, pageHeight - 34f, linePaint)
            canvas?.drawText("Openroot Systems  ·  Private offline report", margin, pageHeight - 18f, footer)
            val pageLabel = "Page $pageNumber"
            canvas?.drawText(pageLabel, pageWidth - margin - footer.measureText(pageLabel), pageHeight - 18f, footer)
            document.finishPage(current)
            page = null
            canvas = null
        }

        private fun money(value: Double): String = "₹" + String.format(Locale("en", "IN"), "%,.2f", value)
        private fun signedMoney(value: Double): String = (if (value < 0) "-" else "+") + money(kotlin.math.abs(value))
    }
}
