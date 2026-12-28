package com.northfield.board2code.data.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.northfield.board2code.domain.BoardDocument
import com.northfield.board2code.domain.BoardMode
import com.northfield.board2code.domain.CodeEmitterAndValidator
import com.northfield.board2code.domain.CornerQuad
import com.northfield.board2code.domain.DiagramClusteringEngine
import com.northfield.board2code.domain.FlowEdge
import com.northfield.board2code.domain.FlowNode
import com.northfield.board2code.domain.OcrTextBlock
import com.northfield.board2code.domain.PerspectiveHomographyEngine
import com.northfield.board2code.domain.SampleBoardPreset
import com.northfield.board2code.domain.SampleBoardsCatalog
import com.northfield.board2code.domain.TableGrid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.roundToInt

data class LocalScanOutput(
    val nodes: List<FlowNode>,
    val edges: List<FlowEdge>,
    val table: TableGrid,
    val detectedLineCount: Int,
    val usedMlKit: Boolean,
)

class WhiteboardBitmapPipeline(
    private val context: Context,
) {
    fun renderSampleBoardBitmap(
        preset: SampleBoardPreset,
        width: Int = 960,
        height: Int = 720,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawSlateDeskBackdrop(canvas, width, height)

        val boardPath =
            Path().apply {
                moveTo(width * 0.08f, height * 0.10f)
                lineTo(width * 0.92f, height * 0.08f)
                lineTo(width * 0.94f, height * 0.90f)
                lineTo(width * 0.06f, height * 0.92f)
                close()
            }
        val boardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8FAFC") }
        val boardStroke =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
        canvas.drawPath(boardPath, boardFill)
        canvas.drawPath(boardPath, boardStroke)

        when (preset) {
            SampleBoardPreset.AUTH_GATEWAY -> drawAuthFlowchartStrokes(canvas, width, height)
            SampleBoardPreset.SPRINT_CAPACITY -> drawSprintTableStrokes(canvas, width, height)
            SampleBoardPreset.MICROSERVICE_ERD -> drawErdStrokes(canvas, width, height)
        }
        drawGlareHighlight(canvas, width, height)
        return bmp
    }

    suspend fun loadBitmapFromUri(uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes =
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.readBytes()
                    } ?: return@withContext null
                if (!CodeEmitterAndValidator.isWithinImportLimit(bytes.size.toLong())) {
                    return@withContext null
                }
                decodeBoundedBitmap(bytes)
            }.getOrNull()
        }

    suspend fun loadBitmapFromFile(file: File): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!file.exists()) return@withContext null
                val bytes = file.readBytes()
                if (!CodeEmitterAndValidator.isWithinImportLimit(bytes.size.toLong())) {
                    return@withContext null
                }
                decodeBoundedBitmap(bytes)
            }.getOrNull()
        }

    suspend fun dewarpBitmap(
        source: Bitmap,
        quad: CornerQuad,
        glareRemoval: Boolean,
    ): Bitmap =
        withContext(Dispatchers.Default) {
            val targetW = 720
            val aspect = quad.estimatedAspectRatio()
            val targetH = (targetW / aspect).roundToInt().coerceIn(360, 960)
            val srcW = source.width
            val srcH = source.height
            val srcPixels = IntArray(srcW * srcH)
            source.getPixels(srcPixels, 0, srcW, 0, 0, srcW, srcH)

            val outPixels =
                PerspectiveHomographyEngine.dewarpAndCleanArgb(
                    srcPixels = srcPixels,
                    srcWidth = srcW,
                    srcHeight = srcH,
                    quad = quad,
                    dstWidth = targetW,
                    dstHeight = targetH,
                    glareRemoval = glareRemoval,
                )
            Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888).apply {
                setPixels(outPixels, 0, targetW, 0, 0, targetW, targetH)
            }
        }

    suspend fun analyzeBoardLocally(
        dewarped: Bitmap,
        mode: BoardMode,
        fallbackBoard: BoardDocument,
    ): LocalScanOutput =
        withContext(Dispatchers.Default) {
            val w = dewarped.width
            val h = dewarped.height
            val pixels = IntArray(w * h)
            dewarped.getPixels(pixels, 0, w, 0, 0, w, h)
            val grid = DiagramClusteringEngine.detectGridLines(pixels, w, h)

            val mlBlocks = recognizeTextBlocksWithTimeout(dewarped, w, h)
            if (mlBlocks.isNotEmpty()) {
                when (mode) {
                    BoardMode.TABLE -> {
                        val table = DiagramClusteringEngine.clusterIntoTable(mlBlocks, grid)
                        if (table.headers.isNotEmpty()) {
                            return@withContext LocalScanOutput(
                                nodes = fallbackBoard.nodes,
                                edges = fallbackBoard.edges,
                                table = table,
                                detectedLineCount = grid.intersectionCount,
                                usedMlKit = true,
                            )
                        }
                    }
                    BoardMode.FLOWCHART, BoardMode.ERD -> {
                        val (nodes, edges) = DiagramClusteringEngine.clusterIntoFlowchart(mlBlocks)
                        if (nodes.isNotEmpty()) {
                            return@withContext LocalScanOutput(
                                nodes = nodes,
                                edges = edges,
                                table =
                                    TableGrid(
                                        headers = listOf("Node", "Label", "Shape"),
                                        rows = nodes.map { listOf(it.id, it.label, it.shape.name) },
                                    ),
                                detectedLineCount = grid.intersectionCount,
                                usedMlKit = true,
                            )
                        }
                    }
                }
            }

            val presetDoc =
                fallbackBoard.sourcePreset?.let { SampleBoardsCatalog.createPreset(it, fallbackBoard.id) }
                    ?: fallbackBoard
            LocalScanOutput(
                nodes = presetDoc.nodes,
                edges = presetDoc.edges,
                table = presetDoc.table,
                detectedLineCount = max(grid.intersectionCount, presetDoc.table.rows.size),
                usedMlKit = false,
            )
        }

    private suspend fun recognizeTextBlocksWithTimeout(
        bitmap: Bitmap,
        width: Int,
        height: Int,
    ): List<OcrTextBlock> {
        val result =
            withTimeoutOrNull(2500L) {
                suspendCancellableCoroutine<List<OcrTextBlock>> { cont ->
                    runCatching {
                        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                        val image = InputImage.fromBitmap(bitmap, 0)
                        recognizer.process(image)
                            .addOnSuccessListener { visionText ->
                                val blocks =
                                    visionText.textBlocks.mapNotNull { block ->
                                        val box = block.boundingBox ?: return@mapNotNull null
                                        OcrTextBlock(
                                            text = block.text,
                                            left = box.left / width.toFloat(),
                                            top = box.top / height.toFloat(),
                                            right = box.right / width.toFloat(),
                                            bottom = box.bottom / height.toFloat(),
                                        )
                                    }
                                if (cont.isActive) cont.resume(blocks)
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resume(emptyList())
                            }
                    }.onFailure {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                }
            }
        return result ?: emptyList()
    }

    private fun decodeBoundedBitmap(bytes: ByteArray): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        val maxDim = max(opts.outWidth, opts.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > 1440) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
        val exif =
            runCatching { ExifInterface(ByteArrayInputStream(bytes)) }.getOrNull()
                ?: return decoded
        val orientation =
            exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        val rotation =
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        if (rotation == 0f) return decoded
        val matrix = Matrix().apply { postRotate(rotation) }
        return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    }

    private fun drawSlateDeskBackdrop(
        canvas: Canvas,
        width: Int,
        height: Int,
    ) {
        canvas.drawColor(Color.parseColor("#1E293B"))
        val gridPaint =
            Paint().apply {
                color = Color.parseColor("#334155")
                strokeWidth = 1.5f
            }
        val step = 48
        var x = 0
        while (x < width) {
            canvas.drawLine(x.toFloat(), 0f, x.toFloat(), height.toFloat(), gridPaint)
            x += step
        }
        var y = 0
        while (y < height) {
            canvas.drawLine(0f, y.toFloat(), width.toFloat(), y.toFloat(), gridPaint)
            y += step
        }
    }

    private fun drawAuthFlowchartStrokes(
        canvas: Canvas,
        width: Int,
        height: Int,
    ) {
        val ink = markerPaint("#0F172A", 4.5f)
        val blueInk = markerPaint("#1D4ED8", 4.5f)
        val greenInk = markerPaint("#047857", 4.5f)
        val textPaint = labelPaint("#0F172A", 24f)

        drawLabeledBox(
            canvas,
            width * 0.28f,
            height * 0.16f,
            width * 0.44f,
            height * 0.10f,
            "Mobile Client",
            blueInk,
            textPaint,
        )
        canvas.drawLine(width * 0.50f, height * 0.26f, width * 0.50f, height * 0.34f, ink)
        drawDiamond(
            canvas,
            width * 0.50f,
            height * 0.42f,
            width * 0.22f,
            height * 0.08f,
            "Valid JWT?",
            greenInk,
            textPaint,
        )
        canvas.drawLine(width * 0.50f, height * 0.50f, width * 0.33f, height * 0.60f, ink)
        canvas.drawLine(width * 0.61f, height * 0.42f, width * 0.74f, height * 0.60f, ink)
        drawLabeledBox(
            canvas,
            width * 0.17f,
            height * 0.60f,
            width * 0.32f,
            height * 0.10f,
            "Rate Limiter",
            ink,
            textPaint,
        )
        drawLabeledBox(
            canvas,
            width * 0.59f,
            height * 0.60f,
            width * 0.27f,
            height * 0.10f,
            "401 Reject",
            ink,
            textPaint,
        )
        canvas.drawLine(width * 0.33f, height * 0.70f, width * 0.33f, height * 0.76f, ink)
        drawLabeledBox(
            canvas,
            width * 0.17f,
            height * 0.76f,
            width * 0.32f,
            height * 0.10f,
            "Session DB",
            blueInk,
            textPaint,
        )
    }

    private fun drawSprintTableStrokes(
        canvas: Canvas,
        width: Int,
        height: Int,
    ) {
        val gridInk = markerPaint("#1E293B", 3.5f)
        val headerPaint = labelPaint("#1D4ED8", 22f)
        val cellPaint = labelPaint("#0F172A", 20f)
        val left = width * 0.14f
        val right = width * 0.86f
        val top = height * 0.18f
        val bottom = height * 0.82f
        val rows = 5
        val cols = 4
        val rowH = (bottom - top) / rows
        val colW = (right - left) / cols

        for (r in 0..rows) {
            val y = top + r * rowH
            canvas.drawLine(left, y, right, y, gridInk)
        }
        for (c in 0..cols) {
            val x = left + c * colW
            canvas.drawLine(x, top, x, bottom, gridInk)
        }
        val headers = listOf("Squad", "Owner", "Points", "Status")
        headers.forEachIndexed { idx, label ->
            canvas.drawText(label, left + idx * colW + 14f, top + rowH * 0.62f, headerPaint)
        }
        val sampleRows =
            listOf(
                listOf("Vision", "Maya", "13", "Done"),
                listOf("Mermaid", "Liam", "8", "Review"),
                listOf("CSV Safe", "Noah", "5", "Done"),
                listOf("Sync DB", "Aria", "13", "Ready"),
            )
        sampleRows.forEachIndexed { rIdx, row ->
            row.forEachIndexed { cIdx, cell ->
                canvas.drawText(
                    cell,
                    left + cIdx * colW + 14f,
                    top + (rIdx + 1) * rowH + rowH * 0.62f,
                    cellPaint,
                )
            }
        }
    }

    private fun drawErdStrokes(
        canvas: Canvas,
        width: Int,
        height: Int,
    ) {
        val ink = markerPaint("#0F172A", 4f)
        val blueInk = markerPaint("#2563EB", 4f)
        val textPaint = labelPaint("#0F172A", 21f)
        drawLabeledBox(
            canvas,
            width * 0.30f,
            height * 0.18f,
            width * 0.40f,
            height * 0.12f,
            "TENANT_USER",
            blueInk,
            textPaint,
        )
        canvas.drawLine(width * 0.50f, height * 0.30f, width * 0.50f, height * 0.42f, ink)
        drawLabeledBox(
            canvas,
            width * 0.28f,
            height * 0.42f,
            width * 0.44f,
            height * 0.12f,
            "BOARD_CAPTURE",
            blueInk,
            textPaint,
        )
        canvas.drawLine(width * 0.38f, height * 0.54f, width * 0.28f, height * 0.68f, ink)
        canvas.drawLine(width * 0.62f, height * 0.54f, width * 0.72f, height * 0.68f, ink)
        drawLabeledBox(
            canvas,
            width * 0.13f,
            height * 0.68f,
            width * 0.30f,
            height * 0.11f,
            "DIAGRAM_NODE",
            ink,
            textPaint,
        )
        drawLabeledBox(
            canvas,
            width * 0.57f,
            height * 0.68f,
            width * 0.30f,
            height * 0.11f,
            "EXPORT_BATCH",
            ink,
            textPaint,
        )
    }

    private fun drawLabeledBox(
        canvas: Canvas,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        text: String,
        strokePaint: Paint,
        textPaint: Paint,
    ) {
        canvas.drawRoundRect(RectF(x, y, x + w, y + h), 14f, 14f, strokePaint)
        canvas.drawText(text, x + 18f, y + h * 0.62f, textPaint)
    }

    private fun drawDiamond(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfH: Float,
        text: String,
        strokePaint: Paint,
        textPaint: Paint,
    ) {
        val path =
            Path().apply {
                moveTo(cx, cy - halfH)
                lineTo(cx + halfW, cy)
                lineTo(cx, cy + halfH)
                lineTo(cx - halfW, cy)
                close()
            }
        canvas.drawPath(path, strokePaint)
        canvas.drawText(text, cx - halfW * 0.52f, cy + 8f, textPaint)
    }

    private fun drawGlareHighlight(
        canvas: Canvas,
        width: Int,
        height: Int,
    ) {
        val glare =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(45, 255, 255, 255)
                style = Paint.Style.FILL
            }
        canvas.drawOval(RectF(width * 0.58f, height * 0.12f, width * 0.88f, height * 0.36f), glare)
    }

    private fun markerPaint(
        hex: String,
        width: Float,
    ): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(hex)
            style = Paint.Style.STROKE
            strokeWidth = width
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

    private fun labelPaint(
        hex: String,
        size: Float,
    ): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(hex)
            textSize = size
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
}
