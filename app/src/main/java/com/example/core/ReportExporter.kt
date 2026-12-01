package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.SecurityReport
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    private fun ensureReportsDir(context: Context): File {
        val dir = File(context.cacheDir, "reports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun buildReportJson(report: SecurityReport): String {
        val findingsArray = JSONArray()
        report.findings.forEach { map ->
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            findingsArray.put(obj)
        }
        val checklistArray = JSONArray(report.remediationChecklist)
        return JSONObject().apply {
            put("platform", "Cyber AI Pro")
            put("reportId", report.id)
            put("projectName", report.projectName)
            put("assessmentDate", formatDate(report.createdAt?.toDate() ?: Date()))
            put("scope", report.scope)
            put("authorizationConfirmed", report.authorizationConfirmed)
            put("resultClassification", report.resultType)
            put("executiveSummary", report.summary)
            put("severityDistribution", JSONObject().apply {
                put("critical", report.criticalCount)
                put("high", report.highCount)
                put("medium", report.mediumCount)
                put("low", report.lowCount)
                put("informational", report.infoCount)
            })
            put("findings", findingsArray)
            put("remediationChecklist", checklistArray)
        }.toString(2)
    }

    fun createPdfFile(context: Context, report: SecurityReport): File {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val maxTextWidth = pageWidth - margin * 2

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 52f

        val titlePaint = Paint().apply {
            color = Color.rgb(0, 122, 75)
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            color = Color.rgb(12, 22, 38)
            textSize = 13f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(35, 45, 65)
            textSize = 10.5f
            isAntiAlias = true
        }
        val metaPaint = Paint().apply {
            color = Color.rgb(90, 105, 130)
            textSize = 9.5f
            isAntiAlias = true
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 44f) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 48f
            }
        }

        fun drawWrapped(text: String, paint: Paint, indent: Float = 0f, lineSpacing: Float = 15f) {
            val words = text.split(Regex("\\s+"))
            var line = StringBuilder()
            val limit = maxTextWidth - indent
            for (word in words) {
                val test = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(test) > limit) {
                    ensureSpace(lineSpacing)
                    canvas.drawText(line.toString(), margin + indent, y, paint)
                    y += lineSpacing
                    line = StringBuilder(word)
                } else {
                    line = StringBuilder(test)
                }
            }
            if (line.isNotEmpty()) {
                ensureSpace(lineSpacing)
                canvas.drawText(line.toString(), margin + indent, y, paint)
                y += lineSpacing
            }
        }

        canvas.drawText("CYBER AI PRO — SECURITY ASSESSMENT REPORT", margin, y, titlePaint)
        y += 22f
        canvas.drawText("Tagline: Learn. Test. Secure. Defend.", margin, y, metaPaint)
        y += 18f

        drawWrapped("Project: ${report.projectName}", headerPaint)
        drawWrapped("Assessment Date: ${formatDate(report.createdAt?.toDate() ?: Date())}", bodyPaint)
        drawWrapped("Scope: ${report.scope}", bodyPaint)
        drawWrapped("Classification: ${report.resultType} | Authorization Confirmed: ${report.authorizationConfirmed}", metaPaint)
        y += 8f

        drawWrapped("Executive Summary", headerPaint)
        drawWrapped(report.summary, bodyPaint)
        y += 8f

        drawWrapped(
            "Severity Distribution — Critical: ${report.criticalCount}, High: ${report.highCount}, Medium: ${report.mediumCount}, Low: ${report.lowCount}, Info: ${report.infoCount}",
            headerPaint
        )
        y += 10f

        drawWrapped("Technical Findings (${report.findings.size})", headerPaint)
        report.findings.forEachIndexed { idx, f ->
            val title = f["title"] ?: "Finding #${idx + 1}"
            val sev = f["severity"] ?: "Informational"
            val evidence = f["evidence"] ?: ""
            val rec = f["recommendation"] ?: ""
            drawWrapped("${idx + 1}. [$sev] $title", headerPaint, indent = 4f)
            if (evidence.isNotBlank()) drawWrapped("Evidence: $evidence", bodyPaint, indent = 12f)
            if (rec.isNotBlank()) drawWrapped("Recommendation: $rec", bodyPaint, indent = 12f)
            y += 6f
        }

        if (report.remediationChecklist.isNotEmpty()) {
            y += 6f
            drawWrapped("Remediation Checklist", headerPaint)
            report.remediationChecklist.forEach { item ->
                drawWrapped("[ ] $item", bodyPaint, indent = 8f)
            }
        }

        pdf.finishPage(page)
        val outFile = File(ensureReportsDir(context), "cyber_report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun shareTextFile(context: Context, filename: String, content: String, mimeType: String, title: String) {
        val file = File(ensureReportsDir(context), filename)
        file.writeText(content)
        shareFile(context, file, mimeType, title)
    }

    fun printReport(context: Context, report: SecurityReport) {
        val pdfFile = createPdfFile(context, report)
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "CyberAIPro_${report.projectName.take(24)}"
        printManager.print(jobName, object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }, null)
    }

    private fun formatDate(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm z", Locale.US).format(date)
}
