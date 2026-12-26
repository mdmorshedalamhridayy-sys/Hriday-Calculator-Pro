package com.example.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.database.HistoryEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun pasteFromClipboard(context: Context): String? {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = cb.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()
    }

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }

    fun exportHistoryToTxt(context: Context, items: List<HistoryEntity>): Result<File> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "hriday_calc_history_${System.currentTimeMillis()}.txt")
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val content = buildString {
            appendLine("HRIDAY CALCULATOR PRO")
            appendLine("Powered by Hriday Studio")
            appendLine("Exported: ${dateFmt.format(Date())}")
            appendLine("Total Entries: ${items.size}")
            appendLine("==========================================")
            appendLine()
            items.forEachIndexed { idx, item ->
                appendLine("${idx + 1}. [${item.toolName}] ${if (item.isPinned) "(Pinned)" else ""}")
                appendLine("   Expr   : ${item.expression}")
                appendLine("   Result : ${item.result}")
                appendLine("   Time   : ${dateFmt.format(Date(item.timestamp))}")
                appendLine("------------------------------------------")
            }
        }
        file.writeText(content, Charsets.UTF_8)
        shareExportedFile(context, file, "text/plain", "Export Calculation History (TXT)")
        file
    }

    fun exportHistoryToPdf(context: Context, items: List<HistoryEntity>): Result<File> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "hriday_calc_report_${System.currentTimeMillis()}.pdf")
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(124, 58, 237)
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(6, 182, 212)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 10f
        }
        val itemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1f
        }

        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 56f

        canvas.drawText("HRIDAY CALCULATOR PRO", margin, y, titlePaint)
        y += 18f
        canvas.drawText("Powered by Hriday Studio • Calculation Report", margin, y, subtitlePaint)
        y += 16f
        canvas.drawText("Generated: ${dateFmt.format(Date())} • Total records: ${items.size}", margin, y, metaPaint)
        y += 14f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 22f

        items.forEachIndexed { idx, item ->
            if (y > pageHeight - 70f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 50f
            }
            val pinMark = if (item.isPinned) " [PINNED]" else ""
            canvas.drawText("${idx + 1}. ${item.toolName}$pinMark", margin, y, itemTitlePaint)
            y += 14f
            canvas.drawText("Expr: ${item.expression.take(80)}", margin + 10f, y, bodyPaint)
            y += 13f
            canvas.drawText("Result: ${item.result.take(70)}   •   ${dateFmt.format(Date(item.timestamp))}", margin + 10f, y, itemTitlePaint)
            y += 10f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 16f
        }

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()

        shareExportedFile(context, file, "application/pdf", "Export Calculation History (PDF)")
        file
    }

    private fun shareExportedFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
