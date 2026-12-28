package com.northfield.board2code.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.board2code.domain.BoardDocument
import com.northfield.board2code.domain.CodeEmitterAndValidator
import com.northfield.board2code.domain.OutputFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ExportedArtifact(
    val file: File,
    val uri: Uri,
    val mimeType: String,
    val fileName: String,
)

class BoardExportManager(
    private val context: Context,
) {
    private val exportDir: File
        get() = File(context.cacheDir, "exports").apply { mkdirs() }

    suspend fun exportSingleBoard(
        board: BoardDocument,
        format: OutputFormat,
    ): ExportedArtifact =
        withContext(Dispatchers.IO) {
            val slug = sanitizeSlug(board.title)
            val ext =
                when (format) {
                    OutputFormat.MERMAID -> "mmd"
                    OutputFormat.MARKDOWN -> "md"
                    OutputFormat.CSV -> "csv"
                    OutputFormat.PLANTUML -> "puml"
                }
            val mime =
                when (format) {
                    OutputFormat.CSV -> "text/csv"
                    OutputFormat.MARKDOWN -> "text/markdown"
                    else -> "text/plain"
                }
            val content = CodeEmitterAndValidator.emit(board, format)
            val fileName = "${slug}_board2code.$ext"
            val outFile = File(exportDir, fileName)
            outFile.writeText(content, Charsets.UTF_8)
            val uri =
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile,
                )
            ExportedArtifact(outFile, uri, mime, fileName)
        }

    suspend fun exportBatchZip(boards: List<BoardDocument>): ExportedArtifact =
        withContext(Dispatchers.IO) {
            val fileName = "board2code_batch_${System.currentTimeMillis()}.zip"
            val outFile = File(exportDir, fileName)
            ZipOutputStream(FileOutputStream(outFile)).use { zip ->
                boards.forEachIndexed { idx, board ->
                    val prefix = "${idx + 1}_${sanitizeSlug(board.title)}"
                    writeZipEntry(zip, "$prefix.mmd", CodeEmitterAndValidator.toMermaid(board))
                    writeZipEntry(zip, "$prefix.md", CodeEmitterAndValidator.toMarkdown(board))
                    if (board.table.headers.isNotEmpty()) {
                        writeZipEntry(zip, "$prefix.csv", CodeEmitterAndValidator.toRfc4180Csv(board.table))
                    }
                    writeZipEntry(zip, "$prefix.puml", CodeEmitterAndValidator.toPlantUml(board))
                }
            }
            val uri =
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile,
                )
            ExportedArtifact(outFile, uri, "application/zip", fileName)
        }

    suspend fun exportArchitecturePdf(board: BoardDocument): ExportedArtifact =
        withContext(Dispatchers.IO) {
            val fileName = "${sanitizeSlug(board.title)}_architecture.pdf"
            val outFile = File(exportDir, fileName)
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            drawPdfReport(page.canvas, board)
            pdf.finishPage(page)
            FileOutputStream(outFile).use { pdf.writeTo(it) }
            pdf.close()

            val uri =
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile,
                )
            ExportedArtifact(outFile, uri, "application/pdf", fileName)
        }

    fun buildShareIntent(
        artifact: ExportedArtifact,
        subject: String,
    ): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = artifact.mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, artifact.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

    private fun drawPdfReport(
        canvas: Canvas,
        board: BoardDocument,
    ) {
        val bgPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val headerPaint = Paint().apply { color = Color.parseColor("#0F172A") }
        canvas.drawRect(0f, 0f, 595f, 88f, headerPaint)

        val titlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
        canvas.drawText("Board2Code Architecture Review", 32f, 40f, titlePaint)

        val subPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#93C5FD")
                textSize = 12f
            }
        canvas.drawText("${board.title} · Mode: ${board.mode.name}", 32f, 64f, subPaint)

        val boxPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#DBEAFE")
                style = Paint.Style.FILL
            }
        val boxBorderPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2563EB")
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
        val nodeTextPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

        var yCursor = 114f
        board.nodes.take(6).forEachIndexed { idx, node ->
            val left = 36f + (idx % 2) * 265f
            val top = yCursor + (idx / 2) * 58f
            val rect = RectF(left, top, left + 235f, top + 40f)
            canvas.drawRoundRect(rect, 8f, 8f, boxPaint)
            canvas.drawRoundRect(rect, 8f, 8f, boxBorderPaint)
            canvas.drawText("${node.id}: ${node.label.take(28)}", left + 12f, top + 24f, nodeTextPaint)
        }

        val codeTop = yCursor + ((board.nodes.take(6).size + 1) / 2) * 58f + 24f
        val codeTitlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 13f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
        canvas.drawText("Generated Specification", 32f, codeTop, codeTitlePaint)

        val monoPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E293B")
                textSize = 10f
                typeface = Typeface.MONOSPACE
            }
        val emitted = CodeEmitterAndValidator.toMarkdown(board)
        var lineY = codeTop + 22f
        emitted.lines().take(28).forEach { line ->
            canvas.drawText(line.take(78), 32f, lineY, monoPaint)
            lineY += 15f
        }
    }

    private fun writeZipEntry(
        zip: ZipOutputStream,
        entryName: String,
        content: String,
    ) {
        zip.putNextEntry(ZipEntry(entryName))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun sanitizeSlug(raw: String): String =
        raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "board" }
}
