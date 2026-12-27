package com.northfield.board2code.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.board2code.domain.BoardDocument
import com.northfield.board2code.domain.BoardMode
import com.northfield.board2code.domain.CornerQuad
import com.northfield.board2code.domain.FlowEdge
import com.northfield.board2code.domain.FlowNode
import com.northfield.board2code.domain.MermaidTheme
import com.northfield.board2code.domain.OutputFormat
import com.northfield.board2code.domain.SampleBoardPreset
import com.northfield.board2code.domain.TableGrid
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "boards")
data class BoardEntity(
    @PrimaryKey val id: String,
    val title: String,
    val mode: String,
    val quadJson: String,
    val nodesJson: String,
    val edgesJson: String,
    val tableJson: String,
    val mermaidTheme: String,
    val sourcePreset: String?,
    val sourceImagePath: String?,
    val glareRemovalEnabled: Boolean,
    val customOverridesJson: String,
    val updatedAtMillis: Long,
    val syncedAtMillis: Long = 0L,
)

object BoardJsonMapper {
    val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun toEntity(
        doc: BoardDocument,
        syncedAtMillis: Long = 0L,
    ): BoardEntity =
        BoardEntity(
            id = doc.id,
            title = doc.title,
            mode = doc.mode.name,
            quadJson = json.encodeToString(doc.quad),
            nodesJson = json.encodeToString(doc.nodes),
            edgesJson = json.encodeToString(doc.edges),
            tableJson = json.encodeToString(doc.table),
            mermaidTheme = doc.mermaidTheme.name,
            sourcePreset = doc.sourcePreset?.name,
            sourceImagePath = doc.sourceImagePath,
            glareRemovalEnabled = doc.glareRemovalEnabled,
            customOverridesJson =
                json.encodeToString(
                    doc.customCodeOverrides.mapKeys { it.key.name },
                ),
            updatedAtMillis = doc.updatedAtMillis,
            syncedAtMillis = syncedAtMillis,
        )

    fun toDomain(entity: BoardEntity): BoardDocument {
        val mode =
            runCatching { BoardMode.valueOf(entity.mode) }.getOrDefault(BoardMode.FLOWCHART)
        val quad =
            runCatching { json.decodeFromString<CornerQuad>(entity.quadJson) }
                .getOrDefault(CornerQuad.DEFAULT_SKEWED)
        val nodes =
            runCatching { json.decodeFromString<List<FlowNode>>(entity.nodesJson) }
                .getOrDefault(emptyList())
        val edges =
            runCatching { json.decodeFromString<List<FlowEdge>>(entity.edgesJson) }
                .getOrDefault(emptyList())
        val table =
            runCatching { json.decodeFromString<TableGrid>(entity.tableJson) }
                .getOrDefault(TableGrid())
        val theme =
            runCatching { MermaidTheme.valueOf(entity.mermaidTheme) }
                .getOrDefault(MermaidTheme.BLUEPRINT)
        val preset =
            entity.sourcePreset?.let { raw ->
                runCatching { SampleBoardPreset.valueOf(raw) }.getOrNull()
            }
        val rawOverrides =
            runCatching { json.decodeFromString<Map<String, String>>(entity.customOverridesJson) }
                .getOrDefault(emptyMap())
        val overrides =
            rawOverrides.mapNotNull { (k, v) ->
                runCatching { OutputFormat.valueOf(k) to v }.getOrNull()
            }.toMap()

        return BoardDocument(
            id = entity.id,
            title = entity.title,
            mode = mode,
            quad = quad,
            nodes = nodes,
            edges = edges,
            table = table,
            mermaidTheme = theme,
            sourcePreset = preset,
            sourceImagePath = entity.sourceImagePath,
            glareRemovalEnabled = entity.glareRemovalEnabled,
            customCodeOverrides = overrides,
            updatedAtMillis = entity.updatedAtMillis,
        )
    }
}
