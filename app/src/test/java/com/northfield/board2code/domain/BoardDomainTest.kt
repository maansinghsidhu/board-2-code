package com.northfield.board2code.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class BoardDomainTest {
    @Test
    fun `homography maps rectified corners accurately back to source quad`() {
        val quad =
            CornerQuad(
                topLeft = NormalizedPoint(0.10f, 0.15f),
                topRight = NormalizedPoint(0.90f, 0.10f),
                bottomRight = NormalizedPoint(0.95f, 0.88f),
                bottomLeft = NormalizedPoint(0.05f, 0.92f),
            )
        val srcW = 1000
        val srcH = 800
        val dstW = 400
        val dstH = 300
        val h = PerspectiveHomographyEngine.computeDestinationToSourceHomography(quad, srcW, srcH, dstW, dstH)

        val (tlX, tlY) = PerspectiveHomographyEngine.projectPoint(h, 0.0, 0.0)
        assertTrue(abs(tlX - 100.0) < 0.5)
        assertTrue(abs(tlY - 120.0) < 0.5)

        val (brX, brY) = PerspectiveHomographyEngine.projectPoint(h, dstW.toDouble(), dstH.toDouble())
        assertTrue(abs(brX - 950.0) < 0.5)
        assertTrue(abs(brY - 704.0) < 0.5)
    }

    @Test
    fun `dewarp lifts whiteboard glare while keeping dark marker ink legible`() {
        val w = 24
        val h = 24
        val src =
            IntArray(w * h) { idx ->
                val x = idx % w
                val y = idx / w
                if (x in 10..14 && y in 10..14) {
                    0xFF101828.toInt()
                } else {
                    0xFFD8DEE9.toInt()
                }
            }
        val out =
            PerspectiveHomographyEngine.dewarpAndCleanArgb(
                srcPixels = src,
                srcWidth = w,
                srcHeight = h,
                quad = CornerQuad.RECTANGLE_DEFAULT,
                dstWidth = 20,
                dstHeight = 20,
                glareRemoval = true,
            )
        assertEquals(400, out.size)
        val centerPixel = out[10 * 20 + 10]
        val centerLuma = ((centerPixel shr 16) and 0xFF)
        assertTrue("Expected dark center stroke, got luma=$centerLuma", centerLuma < 80)
        val cornerPixel = out[0]
        assertEquals(0xFFF8FAFC.toInt(), cornerPixel)
    }

    @Test
    fun `grid line detector locates synthetic horizontal and vertical table borders`() {
        val w = 60
        val h = 60
        val white = 0xFFFFFFFF.toInt()
        val ink = 0xFF111827.toInt()
        val pixels = IntArray(w * h) { white }

        for (x in 5 until 55) {
            pixels[15 * w + x] = ink
            pixels[45 * w + x] = ink
        }
        for (y in 5 until 55) {
            pixels[y * w + 20] = ink
            pixels[y * w + 40] = ink
        }

        val grid = DiagramClusteringEngine.detectGridLines(pixels, w, h)
        assertEquals(2, grid.horizontalLines.size)
        assertEquals(2, grid.verticalLines.size)
        assertEquals(4, grid.intersectionCount)
    }

    @Test
    fun `flowchart clustering infers diamond and database node shapes`() {
        val blocks =
            listOf(
                OcrTextBlock("Start Request", 0.3f, 0.1f, 0.7f, 0.2f),
                OcrTextBlock("Valid Token?", 0.3f, 0.4f, 0.7f, 0.5f),
                OcrTextBlock("Session DB", 0.3f, 0.7f, 0.7f, 0.8f),
            )
        val (nodes, edges) = DiagramClusteringEngine.clusterIntoFlowchart(blocks)
        assertEquals(3, nodes.size)
        assertEquals(NodeShape.STADIUM, nodes[0].shape)
        assertEquals(NodeShape.DIAMOND, nodes[1].shape)
        assertEquals(NodeShape.DATABASE, nodes[2].shape)
        assertEquals(2, edges.size)
    }

    @Test
    fun `csv emitter neutralizes formula injection prefixes and quotes commas`() {
        val table =
            TableGrid(
                headers = listOf("Expr", "Note", "Neg", "At", "Tab"),
                rows =
                    listOf(
                        listOf("=SUM(A1:A2)", "+cmd,calc", "-10", "@user", "\tcell"),
                    ),
            )
        val csv = CodeEmitterAndValidator.toRfc4180Csv(table)
        val lines = csv.split("\r\n")
        assertEquals(2, lines.size)
        assertTrue(lines[1].startsWith("'=SUM(A1:A2),\"'+cmd,calc\",'-10,'@user,'"))

        val validation = CodeEmitterAndValidator.validateCode(OutputFormat.CSV, csv)
        assertTrue(validation.isValid)
        assertEquals(2, validation.primaryCount)
        assertEquals(5, validation.secondaryCount)
    }

    @Test
    fun `validators catch broken mermaid headers, unbalanced brackets, and mismatched csv rows`() {
        val badMermaid =
            CodeEmitterAndValidator.validateCode(
                OutputFormat.MERMAID,
                "invalidHeader\n    A[\"Unclosed --> B",
            )
        assertFalse(badMermaid.isValid)
        assertTrue(badMermaid.errors.size >= 2)

        val badCsv =
            CodeEmitterAndValidator.validateCode(
                OutputFormat.CSV,
                "a,b,c\n1,2",
            )
        assertFalse(badCsv.isValid)
        assertEquals(2, badCsv.errors.first().lineNumber)

        val goodPreset = SampleBoardsCatalog.createPreset(SampleBoardPreset.AUTH_GATEWAY)
        val mermaid = CodeEmitterAndValidator.toMermaid(goodPreset)
        assertTrue(CodeEmitterAndValidator.validateCode(OutputFormat.MERMAID, mermaid).isValid)
    }

    @Test
    fun `import byte size limit rejects empty and oversized payloads`() {
        assertFalse(CodeEmitterAndValidator.isWithinImportLimit(0L))
        assertFalse(CodeEmitterAndValidator.isWithinImportLimit(20_000_000L))
        assertTrue(CodeEmitterAndValidator.isWithinImportLimit(2_000_000L))
    }
}
