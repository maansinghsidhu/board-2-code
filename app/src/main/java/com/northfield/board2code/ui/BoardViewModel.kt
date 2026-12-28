package com.northfield.board2code.ui

import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.board2code.Board2CodeApplication
import com.northfield.board2code.R
import com.northfield.board2code.data.cloud.CloudAuthState
import com.northfield.board2code.data.export.ExportedArtifact
import com.northfield.board2code.data.local.BoardJsonMapper
import com.northfield.board2code.data.local.ThemePreference
import com.northfield.board2code.data.local.WorkspacePreferences
import com.northfield.board2code.domain.BoardDocument
import com.northfield.board2code.domain.BoardMode
import com.northfield.board2code.domain.CodeEmitterAndValidator
import com.northfield.board2code.domain.CornerQuad
import com.northfield.board2code.domain.EntitlementState
import com.northfield.board2code.domain.FlowEdge
import com.northfield.board2code.domain.FlowNode
import com.northfield.board2code.domain.MermaidTheme
import com.northfield.board2code.domain.NodeShape
import com.northfield.board2code.domain.NormalizedPoint
import com.northfield.board2code.domain.OutputFormat
import com.northfield.board2code.domain.ProProduct
import com.northfield.board2code.domain.SampleBoardPreset
import com.northfield.board2code.domain.SampleBoardsCatalog
import com.northfield.board2code.domain.SyntaxValidationResult
import com.northfield.board2code.domain.TableGrid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

enum class InspectorTab {
    CODE,
    VISUAL,
}

enum class ActiveSheet {
    NONE,
    CAPTURE,
    HISTORY,
    PAYWALL,
    SETTINGS,
}

sealed interface UiOneShotEvent {
    data class ShowMessage(val text: String) : UiOneShotEvent

    data class ShareArtifact(val intent: Intent) : UiOneShotEvent
}

data class BoardUiState(
    val activeBoard: BoardDocument = SampleBoardsCatalog.createPreset(SampleBoardPreset.AUTH_GATEWAY),
    val savedBoards: List<BoardDocument> = emptyList(),
    val sourceBitmap: Bitmap? = null,
    val dewarpedBitmap: Bitmap? = null,
    val showDewarpedPreview: Boolean = false,
    val selectedFormat: OutputFormat = OutputFormat.MERMAID,
    val inspectorTab: InspectorTab = InspectorTab.CODE,
    val splitFraction: Float = 0.44f,
    val editedCode: String = CodeEmitterAndValidator.toMermaid(
        SampleBoardsCatalog.createPreset(SampleBoardPreset.AUTH_GATEWAY),
    ),
    val validationResult: SyntaxValidationResult =
        CodeEmitterAndValidator.validateCode(
            OutputFormat.MERMAID,
            CodeEmitterAndValidator.toMermaid(
                SampleBoardsCatalog.createPreset(SampleBoardPreset.AUTH_GATEWAY),
            ),
        ),
    val isScanning: Boolean = false,
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val historySearchQuery: String = "",
    val preferences: WorkspacePreferences = WorkspacePreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudAuth: CloudAuthState = CloudAuthState(),
    val statusBanner: String? = null,
)

class BoardViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {
    private val app = application as Board2CodeApplication
    private val dao = app.database.boardDao()
    private val prefsStore = app.preferencesStore
    private val vision = app.visionPipeline
    private val billing = app.billingRepository
    private val aiService = app.aiService
    private val cloudSync = app.cloudSyncRepository
    private val exportManager = app.exportManager

    private val _uiState = MutableStateFlow(BoardUiState())
    val uiState: StateFlow<BoardUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiOneShotEvent>()
    val events: SharedFlow<UiOneShotEvent> = _events.asSharedFlow()

    private var dewarpJob: Job? = null
    private var hasIncomingIntentOverride: Boolean = false

    init {
        val restoredSplit = savedStateHandle.get<Float>(KEY_SPLIT_FRACTION)
        if (restoredSplit != null) {
            _uiState.update { it.copy(splitFraction = restoredSplit) }
        }
        observePersistenceAndEntitlements()
        seedInitialBoardsIfEmpty()
    }

    private fun observePersistenceAndEntitlements() {
        viewModelScope.launch {
            dao.observeAllBoards().collect { entities ->
                val docs = entities.map(BoardJsonMapper::toDomain)
                _uiState.update { it.copy(savedBoards = docs) }
            }
        }
        viewModelScope.launch {
            prefsStore.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        viewModelScope.launch {
            billing.entitlementState.collect { ent ->
                _uiState.update { it.copy(entitlement = ent) }
            }
        }
        viewModelScope.launch {
            cloudSync.authState.collect { auth ->
                _uiState.update { it.copy(cloudAuth = auth) }
            }
        }
    }

    private fun seedInitialBoardsIfEmpty() {
        viewModelScope.launch {
            val prefs = prefsStore.readSnapshot()
            if (dao.count() == 0) {
                val now = System.currentTimeMillis()
                val samples =
                    listOf(
                        SampleBoardsCatalog.createPreset(SampleBoardPreset.AUTH_GATEWAY, updatedAtMillis = now),
                        SampleBoardsCatalog.createPreset(
                            SampleBoardPreset.SPRINT_CAPACITY,
                            updatedAtMillis = now - 60_000L,
                        ),
                        SampleBoardsCatalog.createPreset(
                            SampleBoardPreset.MICROSERVICE_ERD,
                            updatedAtMillis = now - 120_000L,
                        ),
                    )
                dao.upsertBoards(samples.map { BoardJsonMapper.toEntity(it) })
            }
            if (hasIncomingIntentOverride) return@launch
            val savedBoardId = savedStateHandle.get<String>(KEY_ACTIVE_BOARD_ID) ?: prefs.activeBoardId
            val initialEntity = dao.getBoardById(savedBoardId) ?: dao.getAllBoardsOnce().firstOrNull()
            val initialDoc =
                initialEntity?.let(BoardJsonMapper::toDomain)
                    ?: SampleBoardsCatalog.createPreset(SampleBoardPreset.AUTH_GATEWAY)
            loadBoardIntoWorkspace(initialDoc, refreshBitmap = true)
        }
    }

    fun onAppResume() {
        billing.refreshPurchases()
        cloudSync.refreshAuthSnapshot()
    }

    fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            ACTION_SCAN_BOARD -> {
                hasIncomingIntentOverride = true
                loadSamplePreset(SampleBoardPreset.AUTH_GATEWAY)
                openSheet(ActiveSheet.CAPTURE)
            }
            ACTION_SCAN_TABLE -> {
                hasIncomingIntentOverride = true
                loadSamplePreset(SampleBoardPreset.SPRINT_CAPACITY)
                selectFormat(OutputFormat.CSV)
                openSheet(ActiveSheet.CAPTURE)
            }
            Intent.ACTION_SEND -> {
                val imageUri =
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_STREAM)
                    }
                if (imageUri != null) {
                    hasIncomingIntentOverride = true
                    importImageUri(imageUri)
                }
            }
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun cycleSplitFraction() {
        _uiState.update { state ->
            val next =
                when {
                    state.splitFraction < 0.36f -> 0.44f
                    state.splitFraction < 0.52f -> 0.54f
                    else -> 0.36f
                }
            savedStateHandle[KEY_SPLIT_FRACTION] = next
            state.copy(splitFraction = next)
        }
    }

    fun toggleDewarpedPreview() {
        _uiState.update { it.copy(showDewarpedPreview = !it.showDewarpedPreview) }
    }

    fun toggleGlareRemoval() {
        val updated =
            _uiState.value.activeBoard.copy(
                glareRemovalEnabled = !_uiState.value.activeBoard.glareRemovalEnabled,
                updatedAtMillis = System.currentTimeMillis(),
            )
        _uiState.update { it.copy(activeBoard = updated) }
        scheduleDewarp(updated)
    }

    fun updateQuadCorner(
        cornerIndex: Int,
        point: NormalizedPoint,
    ) {
        val current = _uiState.value.activeBoard
        val updated =
            current.copy(
                quad = current.quad.withCorner(cornerIndex, point),
                updatedAtMillis = System.currentTimeMillis(),
            )
        _uiState.update { it.copy(activeBoard = updated) }
        scheduleDewarp(updated, debounceMs = 40L)
    }

    fun resetQuad() {
        val updated =
            _uiState.value.activeBoard.copy(
                quad = CornerQuad.DEFAULT_SKEWED,
                updatedAtMillis = System.currentTimeMillis(),
            )
        _uiState.update { it.copy(activeBoard = updated) }
        scheduleDewarp(updated)
    }

    fun selectMode(mode: BoardMode) {
        val current = _uiState.value.activeBoard
        val updated =
            current.copy(
                mode = mode,
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        val recommendedFormat =
            when (mode) {
                BoardMode.TABLE -> OutputFormat.CSV
                BoardMode.FLOWCHART, BoardMode.ERD -> OutputFormat.MERMAID
            }
        refreshCodeState(updated, recommendedFormat)
    }

    fun selectFormat(format: OutputFormat) {
        if (format == OutputFormat.PLANTUML && !_uiState.value.entitlement.isPro) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        val board = _uiState.value.activeBoard
        val code = CodeEmitterAndValidator.emit(board, format)
        val validation = CodeEmitterAndValidator.validateCode(format, code)
        _uiState.update {
            it.copy(
                selectedFormat = format,
                editedCode = code,
                validationResult = validation,
            )
        }
    }

    fun selectInspectorTab(tab: InspectorTab) {
        _uiState.update { it.copy(inspectorTab = tab) }
    }

    fun updateBoardTitle(title: String) {
        val updated =
            _uiState.value.activeBoard.copy(
                title = title,
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun updateEditedCode(newCode: String) {
        val format = _uiState.value.selectedFormat
        val current = _uiState.value.activeBoard
        val updatedOverrides = current.customCodeOverrides.toMutableMap().apply { put(format, newCode) }
        val updatedBoard =
            current.copy(
                customCodeOverrides = updatedOverrides,
                updatedAtMillis = System.currentTimeMillis(),
            )
        val validation = CodeEmitterAndValidator.validateCode(format, newCode)
        _uiState.update {
            it.copy(
                activeBoard = updatedBoard,
                editedCode = newCode,
                validationResult = validation,
            )
        }
    }

    fun addFlowNode() {
        val current = _uiState.value.activeBoard
        val idx = current.nodes.size
        val nextId = if (idx < 26) ('A' + idx).toString() else "N${idx + 1}"
        val newNode = FlowNode(id = nextId, label = "Service $nextId", shape = NodeShape.RECTANGLE)
        val newEdges =
            if (current.nodes.isNotEmpty()) {
                current.edges + FlowEdge("e${current.edges.size + 1}", current.nodes.last().id, nextId, "")
            } else {
                current.edges
            }
        val updated =
            current.copy(
                nodes = current.nodes + newNode,
                edges = newEdges,
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun updateFlowNode(
        nodeId: String,
        newLabel: String,
        newShape: NodeShape,
    ) {
        val current = _uiState.value.activeBoard
        val updated =
            current.copy(
                nodes = current.nodes.map { if (it.id == nodeId) it.copy(label = newLabel, shape = newShape) else it },
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun removeFlowNode(nodeId: String) {
        val current = _uiState.value.activeBoard
        val updated =
            current.copy(
                nodes = current.nodes.filterNot { it.id == nodeId },
                edges = current.edges.filterNot { it.fromId == nodeId || it.toId == nodeId },
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun updateEdgeLabel(
        edgeId: String,
        label: String,
    ) {
        val current = _uiState.value.activeBoard
        val updated =
            current.copy(
                edges = current.edges.map { if (it.id == edgeId) it.copy(label = label) else it },
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun updateTableCell(
        rowIndex: Int,
        colIndex: Int,
        value: String,
    ) {
        val current = _uiState.value.activeBoard
        val currentTable = current.table
        val updatedRows =
            currentTable.rows.mapIndexed { rIdx, row ->
                if (rIdx == rowIndex) {
                    row.toMutableList().apply {
                        while (size <= colIndex) add("")
                        this[colIndex] = value
                    }
                } else {
                    row
                }
            }
        val updated =
            current.copy(
                table = currentTable.copy(rows = updatedRows),
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun addTableRow() {
        val current = _uiState.value.activeBoard
        val colCount = current.table.columnCount().coerceAtLeast(3)
        val headers =
            if (current.table.headers.isEmpty()) {
                List(colCount) { "Col ${it + 1}" }
            } else {
                current.table.headers
            }
        val blankRow = List(colCount) { idx -> if (idx == 0) "Item ${current.table.rows.size + 1}" else "-" }
        val updated =
            current.copy(
                table = TableGrid(headers = headers, rows = current.table.rows + listOf(blankRow)),
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun removeTableRow(rowIndex: Int) {
        val current = _uiState.value.activeBoard
        val updatedRows = current.table.rows.filterIndexed { idx, _ -> idx != rowIndex }
        val updated =
            current.copy(
                table = current.table.copy(rows = updatedRows),
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        refreshCodeState(updated, _uiState.value.selectedFormat)
    }

    fun loadSamplePreset(preset: SampleBoardPreset) {
        closeSheet()
        val id = "sample_${preset.name.lowercase()}"
        viewModelScope.launch {
            val existing = dao.getBoardById(id)?.let(BoardJsonMapper::toDomain)
            val doc =
                existing ?: SampleBoardsCatalog.createPreset(
                    preset = preset,
                    id = id,
                    updatedAtMillis = System.currentTimeMillis(),
                )
            loadBoardIntoWorkspace(doc, refreshBitmap = true)
            prefsStore.setActiveBoardId(doc.id)
        }
    }

    fun loadSavedBoard(board: BoardDocument) {
        closeSheet()
        viewModelScope.launch {
            loadBoardIntoWorkspace(board, refreshBitmap = true)
            prefsStore.setActiveBoardId(board.id)
        }
    }

    fun saveActiveBoard() {
        viewModelScope.launch {
            val board = _uiState.value.activeBoard.copy(updatedAtMillis = System.currentTimeMillis())
            dao.upsertBoard(BoardJsonMapper.toEntity(board))
            prefsStore.setActiveBoardId(board.id)
            _uiState.update { it.copy(activeBoard = board) }
            _events.emit(
                UiOneShotEvent.ShowMessage(app.getString(R.string.msg_board_saved, board.title)),
            )
        }
    }

    fun deleteSavedBoard(boardId: String) {
        viewModelScope.launch {
            dao.deleteById(boardId)
        }
    }

    fun updateHistoryQuery(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun createCameraCaptureUri(): Uri {
        val dir = File(app.cacheDir, "captures").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        savedStateHandle[KEY_PENDING_CAMERA_PATH] = file.absolutePath
        return FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
    }

    fun onCameraPhotoCaptured(success: Boolean) {
        val path = savedStateHandle.get<String>(KEY_PENDING_CAMERA_PATH)
        val file = path?.let(::File)
        if (!success || file == null || !file.exists()) return
        closeSheet()
        viewModelScope.launch {
            val bmp = vision.loadBitmapFromFile(file) ?: return@launch
            val newDoc =
                _uiState.value.activeBoard.copy(
                    id = "board_${UUID.randomUUID().toString().take(8)}",
                    title = "Whiteboard Capture",
                    sourcePreset = null,
                    sourceImagePath = file.absolutePath,
                    quad = CornerQuad.RECTANGLE_DEFAULT,
                    customCodeOverrides = emptyMap(),
                    updatedAtMillis = System.currentTimeMillis(),
                )
            applyNewBitmapAndScan(newDoc, bmp)
        }
    }

    fun importImageUri(uri: Uri) {
        closeSheet()
        viewModelScope.launch {
            val bmp = vision.loadBitmapFromUri(uri)
            if (bmp == null) {
                _events.emit(UiOneShotEvent.ShowMessage(app.getString(R.string.msg_import_too_large)))
                return@launch
            }
            val file =
                withContext(Dispatchers.IO) {
                    val capturesDir = File(app.cacheDir, "captures").apply { mkdirs() }
                    File(capturesDir, "import_${System.currentTimeMillis()}.jpg").also { outFile ->
                        FileOutputStream(outFile).use { out ->
                            bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
                        }
                    }
                }
            val newDoc =
                _uiState.value.activeBoard.copy(
                    id = "board_${UUID.randomUUID().toString().take(8)}",
                    title = "Imported Board",
                    sourcePreset = null,
                    sourceImagePath = file.absolutePath,
                    quad = CornerQuad.RECTANGLE_DEFAULT,
                    customCodeOverrides = emptyMap(),
                    updatedAtMillis = System.currentTimeMillis(),
                )
            applyNewBitmapAndScan(newDoc, bmp)
        }
    }

    fun runLocalOcrScan() {
        val board = _uiState.value.activeBoard
        val source = _uiState.value.sourceBitmap ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val dewarped = vision.dewarpBitmap(source, board.quad, board.glareRemovalEnabled)
            val scan = vision.analyzeBoardLocally(dewarped, board.mode, board)
            val updated =
                board.copy(
                    nodes = scan.nodes,
                    edges = scan.edges,
                    table = scan.table,
                    customCodeOverrides = emptyMap(),
                    updatedAtMillis = System.currentTimeMillis(),
                )
            _uiState.update {
                it.copy(
                    dewarpedBitmap = dewarped,
                    showDewarpedPreview = true,
                    isScanning = false,
                    statusBanner =
                        app.getString(R.string.msg_ocr_complete, updated.nodes.size, updated.table.rows.size),
                )
            }
            refreshCodeState(updated, _uiState.value.selectedFormat)
            dao.upsertBoard(BoardJsonMapper.toEntity(updated))
        }
    }

    fun runProAiTopologyParse() {
        if (!_uiState.value.entitlement.isPro) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        val board = _uiState.value.activeBoard
        val source = _uiState.value.sourceBitmap ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val dewarped = vision.dewarpBitmap(source, board.quad, board.glareRemovalEnabled)
            val outcome = aiService.parseWhiteboardTopology(dewarped, board)
            _uiState.update {
                it.copy(
                    dewarpedBitmap = dewarped,
                    showDewarpedPreview = true,
                    isScanning = false,
                    statusBanner = outcome.summaryNote,
                )
            }
            refreshCodeState(outcome.document, _uiState.value.selectedFormat)
            dao.upsertBoard(BoardJsonMapper.toEntity(outcome.document))
        }
    }

    fun copyActiveCodeToClipboard() {
        val code = _uiState.value.editedCode
        val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Board2Code", code))
        viewModelScope.launch {
            _events.emit(
                UiOneShotEvent.ShowMessage(
                    app.getString(R.string.msg_copied_clipboard, _uiState.value.selectedFormat.name),
                ),
            )
        }
    }

    fun shareActiveBoardArtifact() {
        viewModelScope.launch {
            val board = _uiState.value.activeBoard
            val artifact = exportManager.exportSingleBoard(board, _uiState.value.selectedFormat)
            emitShare(artifact, board.title)
        }
    }

    fun exportBatchZip() {
        if (!_uiState.value.entitlement.isPro) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            val boards =
                _uiState.value.savedBoards.ifEmpty { listOf(_uiState.value.activeBoard) }
            val artifact = exportManager.exportBatchZip(boards)
            emitShare(artifact, "Board2Code Batch Export")
        }
    }

    fun exportArchitecturePdf() {
        if (!_uiState.value.entitlement.isPro) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            val board = _uiState.value.activeBoard
            val artifact = exportManager.exportArchitecturePdf(board)
            emitShare(artifact, "${board.title} Architecture Report")
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { prefsStore.setThemePreference(theme) }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDynamicColorEnabled(enabled) }
    }

    fun setMermaidTheme(theme: MermaidTheme) {
        if (!_uiState.value.entitlement.isPro) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            prefsStore.setDefaultMermaidTheme(theme)
            val updated =
                _uiState.value.activeBoard.copy(
                    mermaidTheme = theme,
                    customCodeOverrides = emptyMap(),
                    updatedAtMillis = System.currentTimeMillis(),
                )
            refreshCodeState(updated, OutputFormat.MERMAID)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch { billing.setDebugPreviewPro(enabled) }
    }

    fun purchaseProProduct(
        activity: Activity?,
        product: ProProduct,
    ) {
        if (activity == null) return
        val launched = billing.launchPurchase(activity, product)
        if (!launched) {
            viewModelScope.launch {
                val msg =
                    _uiState.value.entitlement.statusMessage
                        ?: app.getString(R.string.msg_pro_required)
                _events.emit(UiOneShotEvent.ShowMessage(msg))
            }
        }
    }

    fun restorePurchases() {
        billing.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity?) {
        if (activity == null) return
        viewModelScope.launch {
            val result = cloudSync.signInWithGoogle(activity)
            result.onFailure { err ->
                _events.emit(UiOneShotEvent.ShowMessage(err.localizedMessage ?: "Sign-in unavailable"))
            }
        }
    }

    fun signOutCloud() {
        cloudSync.signOut()
    }

    fun syncCloudWorkspace() {
        if (!_uiState.value.entitlement.isPro) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            val boards = _uiState.value.savedBoards.ifEmpty { listOf(_uiState.value.activeBoard) }
            val result = cloudSync.syncAllBoards(boards)
            result.onSuccess { count ->
                _events.emit(UiOneShotEvent.ShowMessage("Synced $count boards"))
            }.onFailure { err ->
                _events.emit(UiOneShotEvent.ShowMessage(err.localizedMessage ?: "Sync unavailable"))
            }
        }
    }

    private suspend fun applyNewBitmapAndScan(
        board: BoardDocument,
        sourceBmp: Bitmap,
    ) {
        _uiState.update {
            it.copy(
                activeBoard = board,
                sourceBitmap = sourceBmp,
                isScanning = true,
                showDewarpedPreview = false,
            )
        }
        val dewarped = vision.dewarpBitmap(sourceBmp, board.quad, board.glareRemovalEnabled)
        val scan = vision.analyzeBoardLocally(dewarped, board.mode, board)
        val populated =
            board.copy(
                nodes = scan.nodes,
                edges = scan.edges,
                table = scan.table,
                customCodeOverrides = emptyMap(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        _uiState.update {
            it.copy(
                dewarpedBitmap = dewarped,
                isScanning = false,
                statusBanner =
                    app.getString(R.string.msg_ocr_complete, populated.nodes.size, populated.table.rows.size),
            )
        }
        refreshCodeState(populated, _uiState.value.selectedFormat)
        dao.upsertBoard(BoardJsonMapper.toEntity(populated))
        prefsStore.setActiveBoardId(populated.id)
    }

    private suspend fun loadBoardIntoWorkspace(
        board: BoardDocument,
        refreshBitmap: Boolean,
    ) {
        val defaultFormat =
            if (board.mode == BoardMode.TABLE) OutputFormat.CSV else OutputFormat.MERMAID
        refreshCodeState(board, defaultFormat)
        if (refreshBitmap) {
            val bmp =
                board.sourceImagePath?.let { path -> vision.loadBitmapFromFile(File(path)) }
                    ?: vision.renderSampleBoardBitmap(
                        board.sourcePreset ?: SampleBoardPreset.AUTH_GATEWAY,
                    )
            val dewarped = vision.dewarpBitmap(bmp, board.quad, board.glareRemovalEnabled)
            _uiState.update {
                it.copy(
                    sourceBitmap = bmp,
                    dewarpedBitmap = dewarped,
                    showDewarpedPreview = false,
                )
            }
        }
    }

    private fun scheduleDewarp(
        board: BoardDocument,
        debounceMs: Long = 0L,
    ) {
        val source = _uiState.value.sourceBitmap ?: return
        dewarpJob?.cancel()
        dewarpJob =
            viewModelScope.launch {
                if (debounceMs > 0L) delay(debounceMs)
                val rectified = vision.dewarpBitmap(source, board.quad, board.glareRemovalEnabled)
                _uiState.update { it.copy(dewarpedBitmap = rectified) }
            }
    }

    private fun refreshCodeState(
        board: BoardDocument,
        format: OutputFormat,
    ) {
        val safeFormat =
            if (format == OutputFormat.PLANTUML && !_uiState.value.entitlement.isPro) {
                OutputFormat.MERMAID
            } else {
                format
            }
        val code = CodeEmitterAndValidator.emit(board, safeFormat)
        val validation = CodeEmitterAndValidator.validateCode(safeFormat, code)
        savedStateHandle[KEY_ACTIVE_BOARD_ID] = board.id
        _uiState.update {
            it.copy(
                activeBoard = board,
                selectedFormat = safeFormat,
                editedCode = code,
                validationResult = validation,
            )
        }
    }

    private suspend fun emitShare(
        artifact: ExportedArtifact,
        subject: String,
    ) {
        val intent = exportManager.buildShareIntent(artifact, subject)
        _events.emit(UiOneShotEvent.ShareArtifact(intent))
    }

    companion object {
        const val ACTION_SCAN_BOARD = "com.northfield.board2code.ACTION_SCAN_BOARD"
        const val ACTION_SCAN_TABLE = "com.northfield.board2code.ACTION_SCAN_TABLE"
        private const val KEY_PENDING_CAMERA_PATH = "pending_camera_path"
        private const val KEY_ACTIVE_BOARD_ID = "active_board_id"
        private const val KEY_SPLIT_FRACTION = "split_fraction"
    }
}
