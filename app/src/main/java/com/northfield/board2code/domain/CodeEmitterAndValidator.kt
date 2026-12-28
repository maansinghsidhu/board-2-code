package com.northfield.board2code.domain

/**
 * Deterministic Mermaid.js, PlantUML, Markdown, and RFC-4180 CSV emitter & syntax validator.
 * Includes spreadsheet formula-injection protection and bounded import validation.
 */
object CodeEmitterAndValidator {
    private const val MAX_IMPORT_BYTES = 12L * 1024L * 1024L
    private val FORMULA_PREFIXES = setOf('=', '+', '-', '@', '\t', '\r')
    private val MERMAID_HEADER_REGEX =
        Regex("""^(flowchart|graph)\s+(TD|TB|BT|RL|LR)\b|^erDiagram\b|^sequenceDiagram\b""")
    private val MERMAID_EDGE_REGEX = Regex("""(-->|-.->|==>|\|\|--o\{|\}o--\|\|)""")

    fun isWithinImportLimit(byteSize: Long): Boolean =
        byteSize in 1L..MAX_IMPORT_BYTES

    fun emit(
        board: BoardDocument,
        format: OutputFormat,
    ): String {
        val override = board.customCodeOverrides[format]
        if (!override.isNullOrBlank()) return override
        return when (format) {
            OutputFormat.MERMAID -> toMermaid(board)
            OutputFormat.MARKDOWN -> toMarkdown(board)
            OutputFormat.CSV -> toRfc4180Csv(board.table)
            OutputFormat.PLANTUML -> toPlantUml(board)
        }
    }

    fun toMermaid(board: BoardDocument): String {
        val themeHeader =
            if (board.mermaidTheme != MermaidTheme.BLUEPRINT) {
                "%%{init: {'theme': '${board.mermaidTheme.directive}'}}%%\n"
            } else {
                ""
            }

        if (board.mode == BoardMode.ERD) {
            val sb = StringBuilder(themeHeader).append("erDiagram\n")
            if (board.edges.isEmpty() && board.nodes.isNotEmpty()) {
                board.nodes.forEach { n ->
                    sb.append("    ").append(sanitizeId(n.label)).append(" {\n        string id PK\n    }\n")
                }
            } else {
                val nodeById = board.nodes.associateBy { it.id }
                board.edges.forEach { edge ->
                    val from = sanitizeId(nodeById[edge.fromId]?.label ?: edge.fromId)
                    val to = sanitizeId(nodeById[edge.toId]?.label ?: edge.toId)
                    val rel = edge.label.ifBlank { "relates" }.replace("\"", "")
                    sb.append("    ").append(from).append(" ||--o{ ")
                        .append(to).append(" : \"").append(rel).append("\"\n")
                }
            }
            return sb.toString().trimEnd()
        }

        if (board.mode == BoardMode.TABLE && board.nodes.isEmpty()) {
            val sb = StringBuilder(themeHeader).append("flowchart TD\n")
            sb.append("    T0[\"Table: ").append(escapeMermaidLabel(board.title)).append("\"]\n")
            board.table.headers.forEachIndexed { idx, col ->
                sb.append("    T0 --> C").append(idx).append("[\"").append(escapeMermaidLabel(col)).append("\"]\n")
            }
            return sb.toString().trimEnd()
        }

        val sb = StringBuilder(themeHeader).append("flowchart TD\n")
        board.nodes.forEach { node ->
            sb.append("    ").append(sanitizeId(node.id)).append(wrapNodeShape(node)).append('\n')
        }
        board.edges.forEach { edge ->
            val from = sanitizeId(edge.fromId)
            val to = sanitizeId(edge.toId)
            val labelPart =
                if (edge.label.isNotBlank()) {
                    "|${escapeMermaidLabel(edge.label)}|"
                } else {
                    ""
                }
            sb.append("    ").append(from).append(" -->").append(labelPart).append(' ').append(to).append('\n')
        }
        return sb.toString().trimEnd()
    }

    fun toPlantUml(board: BoardDocument): String {
        val sb = StringBuilder("@startuml\n")
        sb.append("title ").append(board.title).append('\n')
        if (board.mode == BoardMode.ERD) {
            board.nodes.forEach { node ->
                sb.append("entity \"").append(node.label).append("\" as ").append(sanitizeId(node.id)).append(" {}\n")
            }
            board.edges.forEach { edge ->
                sb.append(sanitizeId(edge.fromId))
                    .append(" ||--o{ ")
                    .append(sanitizeId(edge.toId))
                    .append(if (edge.label.isNotBlank()) " : ${edge.label}" else "")
                    .append('\n')
            }
        } else {
            board.nodes.forEach { node ->
                val keyword =
                    when (node.shape) {
                        NodeShape.DATABASE -> "database"
                        NodeShape.DIAMOND -> "hexagon"
                        else -> "rectangle"
                    }
                sb.append(keyword).append(" \"").append(node.label)
                    .append("\" as ").append(sanitizeId(node.id)).append('\n')
            }
            board.edges.forEach { edge ->
                sb.append(sanitizeId(edge.fromId))
                    .append(" --> ")
                    .append(sanitizeId(edge.toId))
                    .append(if (edge.label.isNotBlank()) " : ${edge.label}" else "")
                    .append('\n')
            }
        }
        sb.append("@enduml")
        return sb.toString()
    }

    fun toMarkdown(board: BoardDocument): String {
        val sb = StringBuilder()
        sb.append("# ").append(board.title).append("\n\n")
        if (board.mode != BoardMode.TABLE && board.nodes.isNotEmpty()) {
            sb.append("```mermaid\n")
            sb.append(toMermaid(board))
            sb.append("\n```\n\n")
        }
        if (board.table.headers.isNotEmpty()) {
            sb.append(toMarkdownTable(board.table))
        }
        return sb.toString().trimEnd()
    }

    fun toMarkdownTable(table: TableGrid): String {
        val colCount = table.columnCount()
        if (colCount == 0) return ""
        val paddedHeaders =
            (0 until colCount).map { idx ->
                escapeMdCell(table.headers.getOrElse(idx) { "Col ${idx + 1}" })
            }
        val sb = StringBuilder()
        sb.append("| ").append(paddedHeaders.joinToString(" | ")).append(" |\n")
        sb.append("| ").append(List(colCount) { "---" }.joinToString(" | ")).append(" |\n")
        table.rows.forEach { row ->
            val paddedRow = (0 until colCount).map { idx -> escapeMdCell(row.getOrElse(idx) { "" }) }
            sb.append("| ").append(paddedRow.joinToString(" | ")).append(" |\n")
        }
        return sb.toString().trimEnd()
    }

    /**
     * Generates RFC-4180 CSV with spreadsheet formula-injection neutralization
     * (prefixes leading =, +, -, @, \t, \r with a single quote ').
     */
    fun toRfc4180Csv(table: TableGrid): String {
        val colCount = table.columnCount()
        if (colCount == 0) return ""
        val sb = StringBuilder()
        val headerLine =
            (0 until colCount).joinToString(",") { idx ->
                encodeCsvCell(table.headers.getOrElse(idx) { "" })
            }
        sb.append(headerLine)
        table.rows.forEach { row ->
            sb.append("\r\n")
            sb.append((0 until colCount).joinToString(",") { idx -> encodeCsvCell(row.getOrElse(idx) { "" }) })
        }
        return sb.toString()
    }

    internal fun neutralizeCsvFormula(raw: String): String {
        if (raw.isEmpty()) return raw
        return if (raw.first() in FORMULA_PREFIXES) "'$raw" else raw
    }

    private fun encodeCsvCell(raw: String): String {
        val safe = neutralizeCsvFormula(raw)
        val needsQuotes = safe.contains(',') || safe.contains('"') || safe.contains('\n') || safe.contains('\r')
        return if (needsQuotes) {
            "\"${safe.replace("\"", "\"\"")}\""
        } else {
            safe
        }
    }

    fun validateCode(
        format: OutputFormat,
        code: String,
    ): SyntaxValidationResult =
        when (format) {
            OutputFormat.MERMAID -> validateMermaid(code)
            OutputFormat.PLANTUML -> validatePlantUml(code)
            OutputFormat.MARKDOWN -> validateMarkdown(code)
            OutputFormat.CSV -> validateCsv(code)
        }

    private fun validateMermaid(code: String): SyntaxValidationResult {
        val lines = code.lines()
        val errors = mutableListOf<SyntaxLineError>()
        val nonCommentLines =
            lines.mapIndexedNotNull { idx, raw ->
                val trimmed = raw.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("%%")) null else (idx + 1) to trimmed
            }
        if (nonCommentLines.isEmpty()) {
            return SyntaxValidationResult(false, 0, 0, listOf(SyntaxLineError(1, "Empty Mermaid diagram")))
        }
        val firstLine = nonCommentLines.first()
        if (!MERMAID_HEADER_REGEX.containsMatchIn(firstLine.second)) {
            errors.add(SyntaxLineError(firstLine.first, "Expected flowchart/graph/erDiagram header"))
        }
        var edgeCount = 0
        val nodeIds = mutableSetOf<String>()
        nonCommentLines.drop(1).forEach { (lineNo, line) ->
            if (!hasBalancedDelimiters(line)) {
                errors.add(SyntaxLineError(lineNo, "Unbalanced brackets or quotes"))
            }
            if (MERMAID_EDGE_REGEX.containsMatchIn(line)) {
                edgeCount++
            }
            val token = line.takeWhile { it.isLetterOrDigit() || it == '_' }
            if (token.isNotEmpty() && token != "end" && token != "subgraph") {
                nodeIds.add(token)
            }
        }
        return SyntaxValidationResult(
            isValid = errors.isEmpty(),
            primaryCount = nodeIds.size,
            secondaryCount = edgeCount,
            errors = errors,
        )
    }

    private fun validatePlantUml(code: String): SyntaxValidationResult {
        val lines = code.lines()
        val errors = mutableListOf<SyntaxLineError>()
        val trimmed = lines.map { it.trim() }.filter { it.isNotEmpty() }
        if (trimmed.isEmpty()) {
            return SyntaxValidationResult(false, 0, 0, listOf(SyntaxLineError(1, "Empty PlantUML block")))
        }
        if (trimmed.first() != "@startuml") {
            errors.add(SyntaxLineError(1, "Missing @startuml header"))
        }
        if (trimmed.last() != "@enduml") {
            errors.add(SyntaxLineError(lines.size, "Missing @enduml footer"))
        }
        val relations = trimmed.count { it.contains("-->") || it.contains("||--") }
        val nodes =
            trimmed.count {
                it.startsWith("rectangle") || it.startsWith("database") ||
                    it.startsWith("entity") || it.startsWith("hexagon")
            }
        return SyntaxValidationResult(errors.isEmpty(), nodes, relations, errors)
    }

    private fun validateMarkdown(code: String): SyntaxValidationResult {
        val lines = code.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) {
            return SyntaxValidationResult(false, 0, 0, listOf(SyntaxLineError(1, "Empty Markdown document")))
        }
        val tableLines =
            code.lines().mapIndexedNotNull { idx, s ->
                if (s.trim().startsWith("|")) (idx + 1) to s.trim() else null
            }
        val errors = mutableListOf<SyntaxLineError>()
        if (tableLines.isNotEmpty()) {
            val expectedCols = tableLines.first().second.split("|").size - 2
            tableLines.forEach { (lineNo, row) ->
                val cols = row.split("|").size - 2
                if (cols != expectedCols || !row.endsWith("|")) {
                    errors.add(SyntaxLineError(lineNo, "Markdown table column count mismatch"))
                }
            }
        }
        return SyntaxValidationResult(
            isValid = errors.isEmpty(),
            primaryCount = lines.size,
            secondaryCount = tableLines.size,
            errors = errors,
        )
    }

    private fun validateCsv(code: String): SyntaxValidationResult {
        val lines = code.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) {
            return SyntaxValidationResult(false, 0, 0, listOf(SyntaxLineError(1, "Empty CSV output")))
        }
        val errors = mutableListOf<SyntaxLineError>()
        var expectedCols = -1
        lines.forEachIndexed { idx, line ->
            val parsedCols = parseCsvLine(line)
            if (parsedCols == null) {
                errors.add(SyntaxLineError(idx + 1, "Unclosed CSV quote"))
            } else if (expectedCols == -1) {
                expectedCols = parsedCols.size
            } else if (parsedCols.size != expectedCols) {
                errors.add(SyntaxLineError(idx + 1, "Expected $expectedCols columns, found ${parsedCols.size}"))
            }
        }
        return SyntaxValidationResult(
            isValid = errors.isEmpty(),
            primaryCount = lines.size,
            secondaryCount = expectedCols.coerceAtLeast(0),
            errors = errors,
        )
    }

    private fun parseCsvLine(line: String): List<String>? {
        val cells = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    current.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    ',' -> {
                        cells.add(current.toString())
                        current.clear()
                    }
                    else -> current.append(ch)
                }
            }
            i++
        }
        if (inQuotes) return null
        cells.add(current.toString())
        return cells
    }

    private fun wrapNodeShape(node: FlowNode): String {
        val safe = escapeMermaidLabel(node.label)
        return when (node.shape) {
            NodeShape.RECTANGLE -> "[\"$safe\"]"
            NodeShape.DIAMOND -> "{\"$safe\"}"
            NodeShape.STADIUM -> "([\"$safe\"])"
            NodeShape.DATABASE -> "[(\"$safe\")]"
        }
    }

    private fun sanitizeId(raw: String): String =
        raw.trim()
            .replace(Regex("[^A-Za-z0-9_]"), "_")
            .ifBlank { "NODE" }

    private fun escapeMermaidLabel(raw: String): String =
        raw.replace("\"", "'").replace("\n", " ").trim()

    private fun escapeMdCell(raw: String): String =
        raw.replace("|", "\\|").replace("\n", " ").trim()

    private fun hasBalancedDelimiters(line: String): Boolean {
        var square = 0
        var curly = 0
        var paren = 0
        var inQuotes = false
        for (ch in line) {
            if (ch == '"') {
                inQuotes = !inQuotes
                continue
            }
            if (inQuotes) continue
            when (ch) {
                '[' -> square++
                ']' -> square--
                '{' -> curly++
                '}' -> curly--
                '(' -> paren++
                ')' -> paren--
            }
            if (square < 0 || curly < 0 || paren < 0) return false
        }
        return !inQuotes && square == 0 && curly == 0 && paren == 0
    }
}
