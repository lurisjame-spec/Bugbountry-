package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.BugReportEntity
import com.example.data.local.PersonalNoteEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 44f

    fun exportBugReportPdf(context: Context, report: BugReportEntity): Result<File> =
        buildMultiPagePdf(
            context = context,
            fileName = "BugReport_${report.id.take(10)}.pdf",
            headerTitle = "BUG BOUNTY REPORT",
            subtitle = "Prepared with Bug Bounty Learning Assistant (Nahamsec #22)",
            sections = listOf(
                "Title" to report.title,
                "Target Scope" to report.target.ifBlank { "Authorized Lab / Target" },
                "Vulnerability Class" to report.vulnClass,
                "Severity" to report.severity,
                "Steps To Reproduce" to report.stepsToReproduce,
                "Security Impact" to report.impact,
                "Recommended Remediation" to report.remediation,
                "Generated At" to formatDate(report.updatedAtMillis)
            )
        )

    fun exportAllNotesAndReportsPdf(
        context: Context,
        notes: List<PersonalNoteEntity>,
        reports: List<BugReportEntity>
    ): Result<File> {
        val sections = mutableListOf<Pair<String, String>>()
        if (reports.isNotEmpty()) {
            reports.forEachIndexed { idx, r ->
                sections.add(
                    "Bug Report #${idx + 1}: ${r.title}" to
                        "Target: ${r.target}\nClass: ${r.vulnClass} | Severity: ${r.severity}\n\nSteps:\n${r.stepsToReproduce}\n\nImpact:\n${r.impact}\n\nRemediation:\n${r.remediation}"
                )
            }
        }
        if (notes.isNotEmpty()) {
            notes.forEachIndexed { idx, n ->
                sections.add(
                    "Study Note #${idx + 1}: ${n.title}" to
                        "Module: ${n.lessonId.ifBlank { "General" }}\n\n${n.content}"
                )
            }
        }
        if (sections.isEmpty()) {
            sections.add("Empty Notebook" to "No bug reports or study notes created yet.")
        }
        return buildMultiPagePdf(
            context = context,
            fileName = "BugBounty_Study_Portfolio.pdf",
            headerTitle = "BUG BOUNTY STUDY & REPORT PORTFOLIO",
            subtitle = "Nahamsec Stream Interview Notes #22 — Offline & Cloud Notebook",
            sections = sections
        )
    }

    fun sharePdf(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export / Share PDF"))
    }

    private fun buildMultiPagePdf(
        context: Context,
        fileName: String,
        headerTitle: String,
        subtitle: String,
        sections: List<Pair<String, String>>
    ): Result<File> = runCatching {
        val pdf = PdfDocument()
        val contentWidth = (PAGE_WIDTH - MARGIN * 2).toInt()

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1524")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 11f
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#007A52")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 11f
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = MARGIN

        canvas.drawText(headerTitle, MARGIN, y + 16f, titlePaint)
        y += 24f
        canvas.drawText(subtitle, MARGIN, y + 12f, subtitlePaint)
        y += 20f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 18f

        fun newPage() {
            pdf.finishPage(page)
            pageNumber++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            y = MARGIN
        }

        sections.forEach { (heading, body) ->
            val headingLayout = StaticLayout.Builder.obtain(
                heading, 0, heading.length, headingPaint, contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

            val safeBody = body.ifBlank { "—" }
            val bodyLayout = StaticLayout.Builder.obtain(
                safeBody, 0, safeBody.length, bodyPaint, contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.15f)
                .build()

            val blockHeight = headingLayout.height + bodyLayout.height + 22f
            if (y + blockHeight > PAGE_HEIGHT - MARGIN && y > MARGIN + 40f) {
                newPage()
            }

            canvas.save()
            canvas.translate(MARGIN, y)
            headingLayout.draw(canvas)
            canvas.restore()
            y += headingLayout.height + 6f

            if (y + bodyLayout.height > PAGE_HEIGHT - MARGIN) {
                newPage()
            }

            canvas.save()
            canvas.translate(MARGIN, y)
            bodyLayout.draw(canvas)
            canvas.restore()
            y += bodyLayout.height + 16f
        }

        pdf.finishPage(page)

        val outDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val outFile = File(outDir, fileName)
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        outFile
    }

    private fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return sdf.format(Date(millis))
    }
}
