package com.northfield.board2code.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.board2code.R
import com.northfield.board2code.data.local.ThemePreference
import com.northfield.board2code.domain.BoardMode
import com.northfield.board2code.domain.MermaidTheme
import com.northfield.board2code.domain.ProProduct
import com.northfield.board2code.domain.SampleBoardPreset
import com.northfield.board2code.ui.components.BoardsHistorySheet
import com.northfield.board2code.ui.components.CaptureAndSamplesSheet
import com.northfield.board2code.ui.components.CodeInspectorPane
import com.northfield.board2code.ui.components.DewarpCanvasPane
import com.northfield.board2code.ui.components.PaywallSheet
import com.northfield.board2code.ui.components.SettingsSyncSheet

@Composable
fun BoardWorkspaceScreen(
    state: BoardUiState,
    snackbarHostState: SnackbarHostState,
    onOpenSheet: (ActiveSheet) -> Unit,
    onCloseSheet: () -> Unit,
    onSelectMode: (BoardMode) -> Unit,
    onCornerDragged: (Int, com.northfield.board2code.domain.NormalizedPoint) -> Unit,
    onResetQuad: () -> Unit,
    onTogglePreview: () -> Unit,
    onToggleGlare: () -> Unit,
    onRunLocalScan: () -> Unit,
    onRunProAiScan: () -> Unit,
    onCycleSplit: () -> Unit,
    onSelectFormat: (com.northfield.board2code.domain.OutputFormat) -> Unit,
    onSelectInspectorTab: (InspectorTab) -> Unit,
    onCodeChanged: (String) -> Unit,
    onAddNode: () -> Unit,
    onUpdateNode: (String, String, com.northfield.board2code.domain.NodeShape) -> Unit,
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
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
    onLoadSample: (SampleBoardPreset) -> Unit,
    onHistoryQueryChange: (String) -> Unit,
    onSelectSavedBoard: (com.northfield.board2code.domain.BoardDocument) -> Unit,
    onDeleteSavedBoard: (String) -> Unit,
    onSelectPlan: (ProProduct) -> Unit,
    onRestorePurchases: () -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectMermaidTheme: (MermaidTheme) -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
        topBar = {
            BlueprintHeaderBar(
                boardTitle = state.activeBoard.title,
                activeMode = state.activeBoard.mode,
                isPro = state.entitlement.isPro,
                onOpenHistory = { onOpenSheet(ActiveSheet.HISTORY) },
                onOpenPaywall = { onOpenSheet(ActiveSheet.PAYWALL) },
                onOpenSettings = { onOpenSheet(ActiveSheet.SETTINGS) },
                onSelectMode = onSelectMode,
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
        ) {
            val isWideLayout = maxWidth >= 600.dp

            if (isWideLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier =
                            Modifier
                                .weight(0.48f)
                                .fillMaxHeight(),
                    ) {
                        DewarpCanvasPane(
                            sourceBitmap = state.sourceBitmap,
                            dewarpedBitmap = state.dewarpedBitmap,
                            quad = state.activeBoard.quad,
                            showDewarpedPreview = state.showDewarpedPreview,
                            glareRemovalEnabled = state.activeBoard.glareRemovalEnabled,
                            isScanning = state.isScanning,
                            isPro = state.entitlement.isPro,
                            onCornerDragged = onCornerDragged,
                            onResetQuad = onResetQuad,
                            onTogglePreview = onTogglePreview,
                            onToggleGlare = onToggleGlare,
                            onOpenCapture = { onOpenSheet(ActiveSheet.CAPTURE) },
                            onRunLocalScan = onRunLocalScan,
                            onRunProAiScan = onRunProAiScan,
                        )
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outline)
                    Box(
                        modifier =
                            Modifier
                                .weight(0.52f)
                                .fillMaxHeight(),
                    ) {
                        CodeInspectorPane(
                            board = state.activeBoard,
                            selectedFormat = state.selectedFormat,
                            inspectorTab = state.inspectorTab,
                            editedCode = state.editedCode,
                            validationResult = state.validationResult,
                            isPro = state.entitlement.isPro,
                            onSelectFormat = onSelectFormat,
                            onSelectTab = onSelectInspectorTab,
                            onCodeChanged = onCodeChanged,
                            onAddNode = onAddNode,
                            onUpdateNode = onUpdateNode,
                            onRemoveNode = onRemoveNode,
                            onUpdateEdgeLabel = onUpdateEdgeLabel,
                            onAddTableRow = onAddTableRow,
                            onUpdateTableCell = onUpdateTableCell,
                            onRemoveTableRow = onRemoveTableRow,
                            onCopyCode = onCopyCode,
                            onShareCode = onShareCode,
                            onSaveBoard = onSaveBoard,
                            onExportZip = onExportZip,
                            onExportPdf = onExportPdf,
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier =
                            Modifier
                                .weight(state.splitFraction)
                                .fillMaxWidth(),
                    ) {
                        DewarpCanvasPane(
                            sourceBitmap = state.sourceBitmap,
                            dewarpedBitmap = state.dewarpedBitmap,
                            quad = state.activeBoard.quad,
                            showDewarpedPreview = state.showDewarpedPreview,
                            glareRemovalEnabled = state.activeBoard.glareRemovalEnabled,
                            isScanning = state.isScanning,
                            isPro = state.entitlement.isPro,
                            onCornerDragged = onCornerDragged,
                            onResetQuad = onResetQuad,
                            onTogglePreview = onTogglePreview,
                            onToggleGlare = onToggleGlare,
                            onOpenCapture = { onOpenSheet(ActiveSheet.CAPTURE) },
                            onRunLocalScan = onRunLocalScan,
                            onRunProAiScan = onRunProAiScan,
                        )
                    }

                    SplitDividerHandle(onCycleSplit = onCycleSplit)

                    Box(
                        modifier =
                            Modifier
                                .weight(1f - state.splitFraction)
                                .fillMaxWidth(),
                    ) {
                        CodeInspectorPane(
                            board = state.activeBoard,
                            selectedFormat = state.selectedFormat,
                            inspectorTab = state.inspectorTab,
                            editedCode = state.editedCode,
                            validationResult = state.validationResult,
                            isPro = state.entitlement.isPro,
                            onSelectFormat = onSelectFormat,
                            onSelectTab = onSelectInspectorTab,
                            onCodeChanged = onCodeChanged,
                            onAddNode = onAddNode,
                            onUpdateNode = onUpdateNode,
                            onRemoveNode = onRemoveNode,
                            onUpdateEdgeLabel = onUpdateEdgeLabel,
                            onAddTableRow = onAddTableRow,
                            onUpdateTableCell = onUpdateTableCell,
                            onRemoveTableRow = onRemoveTableRow,
                            onCopyCode = onCopyCode,
                            onShareCode = onShareCode,
                            onSaveBoard = onSaveBoard,
                            onExportZip = onExportZip,
                            onExportPdf = onExportPdf,
                        )
                    }
                }
            }
        }
    }

    when (state.activeSheet) {
        ActiveSheet.CAPTURE -> {
            CaptureAndSamplesSheet(
                onDismiss = onCloseSheet,
                onTakePhoto = onTakePhoto,
                onPickGallery = onPickGallery,
                onLoadSample = onLoadSample,
            )
        }
        ActiveSheet.HISTORY -> {
            BoardsHistorySheet(
                boards = state.savedBoards,
                searchQuery = state.historySearchQuery,
                isPro = state.entitlement.isPro,
                onQueryChange = onHistoryQueryChange,
                onSelectBoard = onSelectSavedBoard,
                onDeleteBoard = onDeleteSavedBoard,
                onDismiss = onCloseSheet,
            )
        }
        ActiveSheet.PAYWALL -> {
            PaywallSheet(
                entitlement = state.entitlement,
                onSelectPlan = onSelectPlan,
                onRestorePurchases = onRestorePurchases,
                onDismiss = onCloseSheet,
            )
        }
        ActiveSheet.SETTINGS -> {
            SettingsSyncSheet(
                preferences = state.preferences,
                entitlement = state.entitlement,
                cloudAuth = state.cloudAuth,
                onSelectTheme = onSelectTheme,
                onToggleDynamicColor = onToggleDynamicColor,
                onSelectMermaidTheme = onSelectMermaidTheme,
                onToggleDebugPro = onToggleDebugPro,
                onSignInGoogle = onSignInGoogle,
                onSignOutGoogle = onSignOutGoogle,
                onSyncNow = onSyncNow,
                onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                onDismiss = onCloseSheet,
            )
        }
        ActiveSheet.NONE -> Unit
    }
}

@Composable
private fun BlueprintHeaderBar(
    boardTitle: String,
    activeMode: BoardMode,
    isPro: Boolean,
    onOpenHistory: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMode: (BoardMode) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    onClick = onOpenHistory,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("btn_open_history"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = stringResource(R.string.cd_board_history),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = boardTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        onClick = onOpenPaywall,
                        shape = RoundedCornerShape(8.dp),
                        color =
                            if (isPro) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                        modifier = Modifier.testTag("btn_pro_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WorkspacePremium,
                                contentDescription = stringResource(R.string.cd_pro_status),
                                modifier = Modifier.size(15.dp),
                                tint =
                                    if (isPro) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                            )
                            Text(
                                text =
                                    stringResource(
                                        if (isPro) R.string.label_pro_badge else R.string.label_free_badge,
                                    ),
                                style = MaterialTheme.typography.labelMedium,
                                color =
                                    if (isPro) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("btn_open_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                        )
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BoardMode.entries.forEach { mode ->
                    val labelRes =
                        when (mode) {
                            BoardMode.FLOWCHART -> R.string.mode_flowchart
                            BoardMode.TABLE -> R.string.mode_table
                            BoardMode.ERD -> R.string.mode_erd
                        }
                    FilterChip(
                        selected = activeMode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(stringResource(labelRes), maxLines = 1) },
                        modifier = Modifier.testTag("mode_${mode.name.lowercase()}"),
                    )
                }
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
}

@Composable
private fun SplitDividerHandle(
    onCycleSplit: () -> Unit,
) {
    Surface(
        onClick = onCycleSplit,
        color = MaterialTheme.colorScheme.surface,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(26.dp)
                .testTag("split_pane_handle"),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.outline,
            )
            Icon(
                imageVector = Icons.Outlined.DragHandle,
                contentDescription = stringResource(R.string.action_split_cycle),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}
