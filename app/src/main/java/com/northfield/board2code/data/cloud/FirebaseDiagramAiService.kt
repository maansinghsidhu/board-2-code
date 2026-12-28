package com.northfield.board2code.data.cloud

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.board2code.domain.BoardDocument
import com.northfield.board2code.domain.BoardMode
import com.northfield.board2code.domain.FlowEdge
import com.northfield.board2code.domain.FlowNode
import com.northfield.board2code.domain.NodeShape
import com.northfield.board2code.domain.TableGrid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiTopologyPayload(
    val title: String = "",
    val mode: String = "FLOWCHART",
    val nodes: List<FlowNode> = emptyList(),
    val edges: List<FlowEdge> = emptyList(),
    val table: TableGrid = TableGrid(),
)

data class AiParseOutcome(
    val document: BoardDocument,
    val usedLiveGemini: Boolean,
    val summaryNote: String,
)

/**
 * Firebase AI Logic (Gemini 2.5 Flash) multimodal topology recognizer.
 * Degrades cleanly to deterministic offline topology enrichment when Firebase is
 * unconfigured (e.g., PR CI without google-services.json) or offline.
 */
class FirebaseDiagramAiService(
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun parseWhiteboardTopology(
        bitmap: Bitmap,
        currentBoard: BoardDocument,
    ): AiParseOutcome =
        withContext(Dispatchers.IO) {
            val firebaseReady = FirebaseApp.getApps(context).isNotEmpty()
            if (firebaseReady) {
                val liveResult =
                    runCatching {
                        val model =
                            Firebase.ai(backend = GenerativeBackend.googleAI())
                                .generativeModel(modelName = "gemini-2.5-flash")
                        val prompt = buildStructuredPrompt(currentBoard.mode)
                        val response =
                            model.generateContent(
                                content {
                                    image(bitmap)
                                    text(prompt)
                                },
                            )
                        val rawText = response.text.orEmpty()
                        val cleanedJson = extractJsonBlock(rawText)
                        val parsed = json.decodeFromString<AiTopologyPayload>(cleanedJson)
                        applyParsedPayload(currentBoard, parsed)
                    }.getOrNull()

                if (liveResult != null && (liveResult.nodes.isNotEmpty() || liveResult.table.headers.isNotEmpty())) {
                    return@withContext AiParseOutcome(
                        document = liveResult,
                        usedLiveGemini = true,
                        summaryNote =
                            "Gemini 2.5 Flash verified ${liveResult.nodes.size} nodes " +
                                "& ${liveResult.edges.size} edges.",
                    )
                }
            }

            val enriched = enrichOfflineTopology(currentBoard)
            AiParseOutcome(
                document = enriched,
                usedLiveGemini = false,
                summaryNote =
                    "Offline topology validator structured ${enriched.nodes.size} nodes " +
                        "& ${enriched.table.rows.size} rows.",
            )
        }

    private fun buildStructuredPrompt(mode: BoardMode): String =
        """
        Analyze this dewarped whiteboard diagram in ${mode.name} mode.
        Return ONLY valid JSON matching this schema:
        {
          "title": "concise board title",
          "mode": "FLOWCHART|TABLE|ERD",
          "nodes": [{"id":"A","label":"Label","shape":"RECTANGLE|DIAMOND|STADIUM|DATABASE","rowIndex":0,"colIndex":0}],
          "edges": [{"id":"e1","fromId":"A","toId":"B","label":"Yes"}],
          "table": {"headers":["Col1","Col2"],"rows":[["v1","v2"]]}
        }
        Preserve decision diamond branches, arrow labels, and table header columns accurately.
        """.trimIndent()

    private fun extractJsonBlock(raw: String): String {
        val trimmed = raw.trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
    }

    private fun applyParsedPayload(
        current: BoardDocument,
        payload: AiTopologyPayload,
    ): BoardDocument {
        val parsedMode =
            runCatching { BoardMode.valueOf(payload.mode.uppercase()) }.getOrDefault(current.mode)
        return current.copy(
            title = payload.title.ifBlank { current.title },
            mode = parsedMode,
            nodes = if (payload.nodes.isNotEmpty()) payload.nodes else current.nodes,
            edges = if (payload.edges.isNotEmpty()) payload.edges else current.edges,
            table = if (payload.table.headers.isNotEmpty()) payload.table else current.table,
            customCodeOverrides = emptyMap(),
            updatedAtMillis = System.currentTimeMillis(),
        )
    }

    private fun enrichOfflineTopology(current: BoardDocument): BoardDocument {
        if (current.nodes.isNotEmpty() || current.table.headers.isNotEmpty()) {
            val normalizedNodes =
                current.nodes.map { node ->
                    val inferredShape =
                        if (node.label.contains("?")) NodeShape.DIAMOND else node.shape
                    node.copy(shape = inferredShape)
                }
            return current.copy(
                nodes = normalizedNodes,
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        }
        return current
    }
}
