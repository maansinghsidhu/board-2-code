package com.northfield.board2code.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.board2code.R
import com.northfield.board2code.domain.BoardDocument
import com.northfield.board2code.domain.BoardMode
import com.northfield.board2code.domain.FlowNode
import com.northfield.board2code.domain.NodeShape
import com.northfield.board2code.domain.OutputFormat
import com.northfield.board2code.domain.SyntaxValidationResult
import com.northfield.board2code.ui.InspectorTab
import com.northfield.board2code.ui.theme.CodeEditorStyle
import com.northfield.board2code.ui.theme.TabularMetricStyle

@Composable
fun CodeInspectorPane(
    board: BoardDocument,
    selectedFormat: OutputFormat,
    inspectorTab: InspectorTab,
    editedCode: String,
    validationResult: SyntaxValidationResult,
    isPro: Boolean,
    onSelectFormat: (OutputFormat) -> Unit,
    onSelectTab: (InspectorTab) -> Unit,
    onCodeChanged: (String) -> Unit,
    onAddNode: () -> Unit,
    onUpdateNode: (String, String, NodeShape) -> Unit,
    onRemoveNode: (String) -> Unit,
    onUpdateEdgeLabel: (String, String) -> Unit,
    onAddTableRow: () -> Unit,
    onUpdateTableCell: (Int, Int, String) -> Unit,
    onRemoveTableRow: (Int) -> Unit,
    onCopyCode: () -> Unit,
    onShareCode: () -> Unit,
    onSaveBoard: () -> Unit,
    onExportZip: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutputFormat.entries.forEach { format ->
                val formatLabel =
                    when (format) {
                        OutputFormat.MERMAID -> stringResource(R.string.format_mermaid)
                        OutputFormat.MARKDOWN -> stringResource(R.string.format_markdown)
                        OutputFormat.CSV -> stringResource(R.string.format_csv)
                        OutputFormat.PLANTUML -> stringResource(R.string.format_plantuml)
                    }
                val suffix = if (format == OutputFormat.PLANTUML && !isPro) " · PRO" else ""
                FilterChip(
                    selected = selectedFormat == format,
                    onClick = { onSelectFormat(format) },
                    label = { Text(formatLabel + suffix, maxLines = 1) },
                    modifier = Modifier.testTag("format_${format.name.lowercase()}"),
                )
            }
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = inspectorTab == InspectorTab.CODE,
                onClick = { onSelectTab(InspectorTab.CODE) },
                label = { Text(stringResource(R.string.tab_code_editor), maxLines = 1) },
                modifier = Modifier.testTag("tab_code"),
            )
            FilterChip(
                selected = inspectorTab == InspectorTab.VISUAL,
                onClick = { onSelectTab(InspectorTab.VISUAL) },
                label = { Text(stringResource(R.string.tab_visual_editor), maxLines = 1) },
                modifier = Modifier.testTag("tab_visual"),
            )

            ValidationStatusPill(
                format = selectedFormat,
                validation = validationResult,
            )
        }

        when (inspectorTab) {
            InspectorTab.CODE -> {
                SyntaxCodeEditorBox(
                    format = selectedFormat,
                    code = editedCode,
                    onCodeChanged = onCodeChanged,
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                )
            }
            InspectorTab.VISUAL -> {
                VisualStructureEditor(
                    board = board,
                    selectedFormat = selectedFormat,
                    onAddNode = onAddNode,
                    onUpdateNode = onUpdateNode,
                    onRemoveNode = onRemoveNode,
                    onUpdateEdgeLabel = onUpdateEdgeLabel,
                    onAddTableRow = onAddTableRow,
                    onUpdateTableCell = onUpdateTableCell,
                    onRemoveTableRow = onRemoveTableRow,
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                )
            }
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onCopyCode,
                modifier = Modifier.testTag("btn_copy_code"),
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(R.string.action_copy), maxLines = 1)
            }

            OutlinedButton(
                onClick = onShareCode,
                modifier = Modifier.testTag("btn_share_code"),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(R.string.action_share), maxLines = 1)
            }

            OutlinedButton(
                onClick = onSaveBoard,
                modifier = Modifier.testTag("btn_save_board"),
            ) {
                Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(R.string.action_save_board), maxLines = 1)
            }

            OutlinedButton(
                onClick = onExportZip,
                modifier = Modifier.testTag("btn_export_zip"),
            ) {
                Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(R.string.action_export_zip), maxLines = 1)
            }

            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier.testTag("btn_export_pdf"),
            ) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(R.string.action_export_pdf), maxLines = 1)
            }
        }
    }
}

@Composable
private fun ValidationStatusPill(
    format: OutputFormat,
    validation: SyntaxValidationResult,
) {
    val isValid = validation.isValid
    val container =
        if (isValid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer
    val content =
        if (isValid) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = container,
        modifier = Modifier.testTag("syntax_status_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isValid) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(14.dp),
            )
            val label =
                if (isValid) {
                    stringResource(
                        R.string.label_valid_syntax,
                        format.name,
                        validation.primaryCount,
                        validation.secondaryCount,
                    )
                } else {
                    val err = validation.errors.firstOrNull()
                    stringResource(
                        R.string.label_syntax_error,
                        err?.lineNumber ?: 1,
                        err?.message.orEmpty(),
                    )
                }
            Text(
                text = label,
                style = TabularMetricStyle,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SyntaxCodeEditorBox(
    format: OutputFormat,
    code: String,
    onCodeChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val mutedInk = MaterialTheme.colorScheme.onSurfaceVariant

    val transformation =
        remember(format, primary, secondary, tertiary, mutedInk) {
            SyntaxHighlightTransformation(format, primary, secondary, tertiary, mutedInk)
        }

    val lineCount = remember(code) { code.lines().size.coerceAtLeast(1) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp),
        ) {
            Column(
                modifier = Modifier.padding(end = 10.dp),
                horizontalAlignment = Alignment.End,
            ) {
                for (i in 1..lineCount) {
                    Text(
                        text = i.toString(),
                        style = CodeEditorStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            BasicTextField(
                value = code,
                onValueChange = onCodeChanged,
                textStyle = CodeEditorStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(primary),
                visualTransformation = transformation,
                modifier =
                    Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .testTag("code_editor_field"),
            )
        }
    }
}

@Composable
private fun VisualStructureEditor(
    board: BoardDocument,
    selectedFormat: OutputFormat,
    onAddNode: () -> Unit,
    onUpdateNode: (String, String, NodeShape) -> Unit,
    onRemoveNode: (String) -> Unit,
    onUpdateEdgeLabel: (String, String) -> Unit,
    onAddTableRow: () -> Unit,
    onUpdateTableCell: (Int, Int, String) -> Unit,
    onRemoveTableRow: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showTableEditor =
        board.mode == BoardMode.TABLE || selectedFormat == OutputFormat.CSV

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        if (showTableEditor) {
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = board.table.headers.joinToString(" · "),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = onAddTableRow,
                            modifier = Modifier.testTag("btn_add_table_row"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.cd_add_row))
                        }
                    }
                }
                if (board.table.rows.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.label_empty_table),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    itemsIndexed(board.table.rows) { rIdx, row ->
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.label_table_row, rIdx + 1),
                                    style = TabularMetricStyle,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                IconButton(
                                    onClick = { onRemoveTableRow(rIdx) },
                                    modifier = Modifier.testTag("btn_delete_row_$rIdx"),
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_remove_item),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            row.forEachIndexed { cIdx, cellVal ->
                                val colTitle = board.table.headers.getOrElse(cIdx) { "Col ${cIdx + 1}" }
                                OutlinedTextField(
                                    value = cellVal,
                                    onValueChange = { onUpdateTableCell(rIdx, cIdx, it) },
                                    label = { Text(colTitle) },
                                    singleLine = true,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .testTag("cell_${rIdx}_$cIdx"),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = board.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = onAddNode,
                            modifier = Modifier.testTag("btn_add_node"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.cd_add_node))
                        }
                    }
                }
                if (board.nodes.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.label_empty_nodes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(board.nodes, key = { it.id }) { node ->
                        NodeEditorCard(
                            node = node,
                            onUpdateNode = onUpdateNode,
                            onRemoveNode = onRemoveNode,
                        )
                    }
                    items(board.edges, key = { it.id }) { edge ->
                        OutlinedTextField(
                            value = edge.label,
                            onValueChange = { onUpdateEdgeLabel(edge.id, it) },
                            label = { Text("${edge.fromId} → ${edge.toId}") },
                            singleLine = true,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .testTag("edge_input_${edge.id}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NodeEditorCard(
    node: FlowNode,
    onUpdateNode: (String, String, NodeShape) -> Unit,
    onRemoveNode: (String) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = node.label,
            onValueChange = { onUpdateNode(node.id, it, node.shape) },
            label = { Text("${node.id} · ${stringResource(R.string.label_node_label)}") },
            singleLine = true,
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("node_input_${node.id}"),
        )
        FilterChip(
            selected = node.shape != NodeShape.RECTANGLE,
            onClick = {
                val shapes = NodeShape.entries
                val next = shapes[(shapes.indexOf(node.shape) + 1) % shapes.size]
                onUpdateNode(node.id, node.label, next)
            },
            label = { Text(node.shape.name.take(4)) },
            modifier = Modifier.testTag("node_shape_${node.id}"),
        )
        IconButton(
            onClick = { onRemoveNode(node.id) },
            modifier = Modifier.testTag("btn_delete_node_${node.id}"),
        ) {
            Icon(
                Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.cd_remove_item),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private class SyntaxHighlightTransformation(
    private val format: OutputFormat,
    private val primary: Color,
    private val secondary: Color,
    private val tertiary: Color,
    private val mutedInk: Color,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val highlighted =
            buildAnnotatedString {
                append(raw)
                val keywordRegex =
                    when (format) {
                        OutputFormat.MERMAID -> Regex("""\b(flowchart|graph|erDiagram|TD|LR)\b|%%.*""")
                        OutputFormat.PLANTUML ->
                            Regex(
                                """(@startuml|@enduml|\btitle\b|\brectangle\b|\bdatabase\b|\bentity\b|\bhexagon\b)""",
                            )
                        OutputFormat.MARKDOWN -> Regex("""^#{1,3}\s.*|```mermaid|```|\|""")
                        OutputFormat.CSV -> Regex("""","|,""")
                    }
                keywordRegex.findAll(raw).forEach { match ->
                    addStyle(
                        SpanStyle(color = primary, fontWeight = FontWeight.SemiBold),
                        match.range.first,
                        match.range.last + 1,
                    )
                }
                Regex("""(-->|-.->|==>|\|\|--o\{)""").findAll(raw).forEach { match ->
                    addStyle(
                        SpanStyle(color = tertiary, fontWeight = FontWeight.Bold),
                        match.range.first,
                        match.range.last + 1,
                    )
                }
                Regex("""\"[^\"]*\"""").findAll(raw).forEach { match ->
                    addStyle(
                        SpanStyle(color = secondary),
                        match.range.first,
                        match.range.last + 1,
                    )
                }
                Regex("""^\|?\s*-{3,}.*""", RegexOption.MULTILINE).findAll(raw).forEach { match ->
                    addStyle(
                        SpanStyle(color = mutedInk),
                        match.range.first,
                        match.range.last + 1,
                    )
                }
            }
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}
