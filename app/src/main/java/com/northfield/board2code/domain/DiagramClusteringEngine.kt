package com.northfield.board2code.domain

import kotlin.math.abs
import kotlin.math.max

data class OcrTextBlock(
    val text: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}

data class GridDetectionResult(
    val horizontalLines: List<Float>,
    val verticalLines: List<Float>,
) {
    val intersectionCount: Int
        get() = horizontalLines.size * verticalLines.size
}

/**
 * Pure-Kotlin structural clustering engine:
 * 1) Detects horizontal & vertical whiteboard table grid lines via dark-pixel projection profiles.
 * 2) Clusters OCR text blocks into TableGrid rows/columns or Flowchart nodes/edges.
 */
object DiagramClusteringEngine {
    fun detectGridLines(
        argbPixels: IntArray,
        width: Int,
        height: Int,
    ): GridDetectionResult {
        if (width < 12 || height < 12 || argbPixels.size < width * height) {
            return GridDetectionResult(emptyList(), emptyList())
        }
        val rowDarkCounts = IntArray(height)
        val colDarkCounts = IntArray(width)

        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                val c = argbPixels[rowOffset + x]
                val luma = (((c shr 16) and 0xFF) * 3 + ((c shr 8) and 0xFF) * 6 + (c and 0xFF)) / 10
                if (luma < 155) {
                    rowDarkCounts[y]++
                    colDarkCounts[x]++
                }
            }
        }

        val hLines = extractPeaks(rowDarkCounts, (width * 0.42f).toInt(), height)
        val vLines = extractPeaks(colDarkCounts, (height * 0.42f).toInt(), width)
        return GridDetectionResult(hLines, vLines)
    }

    private fun extractPeaks(
        counts: IntArray,
        threshold: Int,
        totalSize: Int,
    ): List<Float> {
        val peaks = mutableListOf<Float>()
        var idx = 0
        while (idx < counts.size) {
            if (counts[idx] >= threshold) {
                val start = idx
                while (idx + 1 < counts.size && counts[idx + 1] >= threshold) {
                    idx++
                }
                val center = (start + idx) / 2f
                peaks.add(center / totalSize.toFloat())
            }
            idx++
        }
        return peaks
    }

    fun clusterIntoTable(
        blocks: List<OcrTextBlock>,
        grid: GridDetectionResult = GridDetectionResult(emptyList(), emptyList()),
    ): TableGrid {
        val cleanBlocks = blocks.filter { it.text.isNotBlank() }
        if (cleanBlocks.isEmpty()) {
            return TableGrid()
        }

        val rowCenters =
            if (grid.horizontalLines.size >= 2) {
                grid.horizontalLines.zipWithNext { a, b -> (a + b) / 2f }
            } else {
                clusterCoordinates(cleanBlocks.map { it.centerY }, tolerance = 0.06f)
            }

        val colCenters =
            if (grid.verticalLines.size >= 2) {
                grid.verticalLines.zipWithNext { a, b -> (a + b) / 2f }
            } else {
                clusterCoordinates(cleanBlocks.map { it.centerX }, tolerance = 0.09f)
            }

        val rowCount = max(1, rowCenters.size)
        val colCount = max(1, colCenters.size)
        val matrix = Array(rowCount) { Array(colCount) { mutableListOf<String>() } }

        for (block in cleanBlocks.sortedBy { it.left }) {
            val rIdx = nearestIndex(rowCenters, block.centerY)
            val cIdx = nearestIndex(colCenters, block.centerX)
            matrix[rIdx][cIdx].add(block.text.trim())
        }

        val mergedRows =
            matrix.map { row ->
                row.map { cellParts -> cellParts.joinToString(" ").trim() }
            }.filter { row -> row.any { it.isNotEmpty() } }

        if (mergedRows.isEmpty()) return TableGrid()
        val headers = mergedRows.first().mapIndexed { i, v -> v.ifBlank { "Col ${i + 1}" } }
        val dataRows = if (mergedRows.size > 1) mergedRows.drop(1) else emptyList()
        return TableGrid(headers = headers, rows = dataRows)
    }

    fun clusterIntoFlowchart(blocks: List<OcrTextBlock>): Pair<List<FlowNode>, List<FlowEdge>> {
        val clean =
            blocks
                .map { it.copy(text = it.text.trim().replace("\n", " ")) }
                .filter { it.text.isNotBlank() }
                .sortedWith(compareBy<OcrTextBlock> { (it.centerY * 10f).toInt() }.thenBy { it.centerX })

        if (clean.isEmpty()) return emptyList<FlowNode>() to emptyList()

        val rowClusters = clusterCoordinates(clean.map { it.centerY }, tolerance = 0.08f)
        val nodes =
            clean.mapIndexed { idx, block ->
                val nodeId = indexToNodeId(idx)
                val shape = inferShape(block.text)
                val rowIdx = nearestIndex(rowClusters, block.centerY)
                FlowNode(
                    id = nodeId,
                    label = block.text.take(44),
                    shape = shape,
                    rowIndex = rowIdx,
                    colIndex = idx,
                )
            }

        val edges = mutableListOf<FlowEdge>()
        for (i in 0 until nodes.size - 1) {
            val from = nodes[i]
            val to = nodes[i + 1]
            val edgeLabel =
                if (from.shape == NodeShape.DIAMOND) {
                    if (i % 2 == 0) "Yes" else "No"
                } else {
                    ""
                }
            edges.add(
                FlowEdge(
                    id = "e${i + 1}",
                    fromId = from.id,
                    toId = to.id,
                    label = edgeLabel,
                ),
            )
        }
        return nodes to edges
    }

    private fun inferShape(label: String): NodeShape {
        val lower = label.lowercase()
        return when {
            label.contains("?") || lower.startsWith("if ") || lower.contains("valid") || lower.contains("check") ->
                NodeShape.DIAMOND
            lower.contains("db") || lower.contains("store") || lower.contains("cache") || lower.contains("sql") ->
                NodeShape.DATABASE
            lower.contains("start") || lower.contains("end") || lower.contains("client") || lower.contains("reject") ->
                NodeShape.STADIUM
            else -> NodeShape.RECTANGLE
        }
    }

    private fun clusterCoordinates(
        coords: List<Float>,
        tolerance: Float,
    ): List<Float> {
        if (coords.isEmpty()) return emptyList()
        val sorted = coords.sorted()
        val clusters = mutableListOf<MutableList<Float>>()
        for (value in sorted) {
            val last = clusters.lastOrNull()
            if (last == null || abs(last.average().toFloat() - value) > tolerance) {
                clusters.add(mutableListOf(value))
            } else {
                last.add(value)
            }
        }
        return clusters.map { it.average().toFloat() }
    }

    private fun nearestIndex(
        centers: List<Float>,
        value: Float,
    ): Int {
        if (centers.isEmpty()) return 0
        var bestIdx = 0
        var bestDist = Float.MAX_VALUE
        centers.forEachIndexed { idx, c ->
            val d = abs(c - value)
            if (d < bestDist) {
                bestDist = d
                bestIdx = idx
            }
        }
        return bestIdx
    }

    private fun indexToNodeId(index: Int): String =
        if (index < 26) {
            ('A' + index).toString()
        } else {
            "N$index"
        }
}
