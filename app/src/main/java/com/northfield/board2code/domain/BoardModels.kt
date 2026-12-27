package com.northfield.board2code.domain

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max

@Serializable
enum class BoardMode {
    FLOWCHART,
    TABLE,
    ERD,
}

@Serializable
enum class OutputFormat {
    MERMAID,
    MARKDOWN,
    CSV,
    PLANTUML,
}

@Serializable
enum class NodeShape {
    RECTANGLE,
    DIAMOND,
    STADIUM,
    DATABASE,
}

@Serializable
data class NormalizedPoint(
    val x: Float,
    val y: Float,
) {
    fun clamped(): NormalizedPoint =
        NormalizedPoint(
            x = x.coerceIn(0.02f, 0.98f),
            y = y.coerceIn(0.02f, 0.98f),
        )
}

@Serializable
data class CornerQuad(
    val topLeft: NormalizedPoint = NormalizedPoint(0.08f, 0.10f),
    val topRight: NormalizedPoint = NormalizedPoint(0.92f, 0.08f),
    val bottomRight: NormalizedPoint = NormalizedPoint(0.94f, 0.90f),
    val bottomLeft: NormalizedPoint = NormalizedPoint(0.06f, 0.92f),
) {
    fun asList(): List<NormalizedPoint> = listOf(topLeft, topRight, bottomRight, bottomLeft)

    fun withCorner(index: Int, point: NormalizedPoint): CornerQuad {
        val safe = point.clamped()
        return when (index) {
            0 -> copy(topLeft = safe)
            1 -> copy(topRight = safe)
            2 -> copy(bottomRight = safe)
            else -> copy(bottomLeft = safe)
        }
    }

    fun estimatedAspectRatio(): Float {
        val topW = hypot((topRight.x - topLeft.x).toDouble(), (topRight.y - topLeft.y).toDouble())
        val botW = hypot((bottomRight.x - bottomLeft.x).toDouble(), (bottomRight.y - bottomLeft.y).toDouble())
        val leftH = hypot((bottomLeft.x - topLeft.x).toDouble(), (bottomLeft.y - topLeft.y).toDouble())
        val rightH = hypot((bottomRight.x - topRight.x).toDouble(), (bottomRight.y - topRight.y).toDouble())
        val avgW = max(0.05, (topW + botW) / 2.0)
        val avgH = max(0.05, (leftH + rightH) / 2.0)
        return (avgW / avgH).toFloat().coerceIn(0.4f, 2.5f)
    }

    fun skewPercentage(): Int {
        val dxTop = abs(topRight.y - topLeft.y)
        val dxBot = abs(bottomRight.y - bottomLeft.y)
        val dyLeft = abs(bottomLeft.x - topLeft.x)
        val dyRight = abs(bottomRight.x - topRight.x)
        return ((dxTop + dxBot + dyLeft + dyRight) * 100f).toInt().coerceIn(0, 99)
    }

    companion object {
        val DEFAULT_SKEWED = CornerQuad()
        val RECTANGLE_DEFAULT =
            CornerQuad(
                topLeft = NormalizedPoint(0.08f, 0.08f),
                topRight = NormalizedPoint(0.92f, 0.08f),
                bottomRight = NormalizedPoint(0.92f, 0.92f),
                bottomLeft = NormalizedPoint(0.08f, 0.92f),
            )
    }
}

@Serializable
data class FlowNode(
    val id: String,
    val label: String,
    val shape: NodeShape = NodeShape.RECTANGLE,
    val rowIndex: Int = 0,
    val colIndex: Int = 0,
)

@Serializable
data class FlowEdge(
    val id: String,
    val fromId: String,
    val toId: String,
    val label: String = "",
)

@Serializable
data class TableGrid(
    val headers: List<String> = emptyList(),
    val rows: List<List<String>> = emptyList(),
) {
    fun columnCount(): Int = max(headers.size, rows.maxOfOrNull { it.size } ?: 0)
}

@Serializable
data class SyntaxLineError(
    val lineNumber: Int,
    val message: String,
)

@Serializable
data class SyntaxValidationResult(
    val isValid: Boolean,
    val primaryCount: Int,
    val secondaryCount: Int,
    val errors: List<SyntaxLineError> = emptyList(),
)

@Serializable
enum class SampleBoardPreset {
    AUTH_GATEWAY,
    SPRINT_CAPACITY,
    MICROSERVICE_ERD,
}

@Serializable
data class BoardDocument(
    val id: String,
    val title: String,
    val mode: BoardMode,
    val quad: CornerQuad = CornerQuad.DEFAULT_SKEWED,
    val nodes: List<FlowNode> = emptyList(),
    val edges: List<FlowEdge> = emptyList(),
    val table: TableGrid = TableGrid(),
    val mermaidTheme: MermaidTheme = MermaidTheme.BLUEPRINT,
    val sourcePreset: SampleBoardPreset? = SampleBoardPreset.AUTH_GATEWAY,
    val sourceImagePath: String? = null,
    val glareRemovalEnabled: Boolean = true,
    val customCodeOverrides: Map<OutputFormat, String> = emptyMap(),
    val updatedAtMillis: Long = 0L,
)

object SampleBoardsCatalog {
    fun createPreset(
        preset: SampleBoardPreset,
        id: String = "sample_${preset.name.lowercase()}",
        updatedAtMillis: Long = 1_735_300_000_000L,
    ): BoardDocument =
        when (preset) {
            SampleBoardPreset.AUTH_GATEWAY ->
                BoardDocument(
                    id = id,
                    title = "OAuth2 API Gateway",
                    mode = BoardMode.FLOWCHART,
                    quad = CornerQuad.DEFAULT_SKEWED,
                    nodes =
                        listOf(
                            FlowNode("A", "Mobile Client", NodeShape.STADIUM, 0, 0),
                            FlowNode("B", "Valid JWT?", NodeShape.DIAMOND, 1, 0),
                            FlowNode("C", "Rate Limiter", NodeShape.RECTANGLE, 2, 0),
                            FlowNode("D", "401 Reject", NodeShape.STADIUM, 2, 1),
                            FlowNode("E", "Session DB", NodeShape.DATABASE, 3, 0),
                        ),
                    edges =
                        listOf(
                            FlowEdge("e1", "A", "B", "Bearer"),
                            FlowEdge("e2", "B", "C", "Yes"),
                            FlowEdge("e3", "B", "D", "No"),
                            FlowEdge("e4", "C", "E", "Quota OK"),
                        ),
                    table =
                        TableGrid(
                            headers = listOf("Node", "Label", "Shape"),
                            rows =
                                listOf(
                                    listOf("A", "Mobile Client", "Stadium"),
                                    listOf("B", "Valid JWT?", "Diamond"),
                                    listOf("C", "Rate Limiter", "Process"),
                                    listOf("D", "401 Reject", "Stadium"),
                                    listOf("E", "Session DB", "Database"),
                                ),
                        ),
                    sourcePreset = SampleBoardPreset.AUTH_GATEWAY,
                    updatedAtMillis = updatedAtMillis,
                )

            SampleBoardPreset.SPRINT_CAPACITY ->
                BoardDocument(
                    id = id,
                    title = "Sprint 14 Capacity Grid",
                    mode = BoardMode.TABLE,
                    quad =
                        CornerQuad(
                            topLeft = NormalizedPoint(0.10f, 0.12f),
                            topRight = NormalizedPoint(0.91f, 0.09f),
                            bottomRight = NormalizedPoint(0.93f, 0.89f),
                            bottomLeft = NormalizedPoint(0.07f, 0.91f),
                        ),
                    nodes =
                        listOf(
                            FlowNode("T1", "Core OCR", NodeShape.RECTANGLE, 0, 0),
                            FlowNode("T2", "Cloud Sync", NodeShape.RECTANGLE, 1, 0),
                        ),
                    edges = listOf(FlowEdge("et1", "T1", "T2", "Depends")),
                    table =
                        TableGrid(
                            headers = listOf("Squad", "Owner", "Points", "Status"),
                            rows =
                                listOf(
                                    listOf("Vision OCR", "Maya", "13", "Done"),
                                    listOf("Mermaid AST", "Liam", "8", "In Review"),
                                    listOf("CSV Sanitizer", "Noah", "5", "Done"),
                                    listOf("Cloud Sync", "Aria", "13", "Ready"),
                                ),
                        ),
                    sourcePreset = SampleBoardPreset.SPRINT_CAPACITY,
                    updatedAtMillis = updatedAtMillis,
                )

            SampleBoardPreset.MICROSERVICE_ERD ->
                BoardDocument(
                    id = id,
                    title = "Sync Tenant Schema",
                    mode = BoardMode.ERD,
                    quad = CornerQuad.DEFAULT_SKEWED,
                    nodes =
                        listOf(
                            FlowNode("U", "TENANT_USER", NodeShape.DATABASE, 0, 0),
                            FlowNode("B", "BOARD_CAPTURE", NodeShape.RECTANGLE, 1, 0),
                            FlowNode("N", "DIAGRAM_NODE", NodeShape.RECTANGLE, 2, 0),
                            FlowNode("X", "EXPORT_BATCH", NodeShape.STADIUM, 2, 1),
                        ),
                    edges =
                        listOf(
                            FlowEdge("r1", "U", "B", "owns"),
                            FlowEdge("r2", "B", "N", "contains"),
                            FlowEdge("r3", "B", "X", "exports"),
                        ),
                    table =
                        TableGrid(
                            headers = listOf("Entity", "Primary Key", "Relation"),
                            rows =
                                listOf(
                                    listOf("TENANT_USER", "uid", "1:N captures"),
                                    listOf("BOARD_CAPTURE", "board_id", "1:N nodes"),
                                    listOf("DIAGRAM_NODE", "node_id", "N:1 capture"),
                                    listOf("EXPORT_BATCH", "batch_id", "N:1 capture"),
                                ),
                        ),
                    sourcePreset = SampleBoardPreset.MICROSERVICE_ERD,
                    updatedAtMillis = updatedAtMillis,
                )
        }
}
