package com.northfield.board2code

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.board2code.ui.BoardViewModel
import com.northfield.board2code.ui.BoardWorkspaceScreen
import com.northfield.board2code.ui.UiOneShotEvent
import com.northfield.board2code.ui.theme.Board2CodeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: BoardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            viewModel.handleIncomingIntent(intent)
        }

        setContent {
            Board2CodeAppRoot()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    private fun Board2CodeAppRoot() {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val uiScope = rememberCoroutineScope()

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            viewModel.onAppResume()
        }

        val cameraLauncher =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicture(),
            ) { captured ->
                viewModel.onCameraPhotoCaptured(captured)
            }

        val launchCameraSafe: () -> Unit = {
            runCatching {
                cameraLauncher.launch(viewModel.createCameraCaptureUri())
            }.onFailure {
                uiScope.launch {
                    snackbarHostState.showSnackbar(getString(R.string.msg_camera_permission_needed))
                }
            }
        }

        val permissionLauncher =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { granted ->
                if (granted) {
                    launchCameraSafe()
                } else {
                    uiScope.launch {
                        snackbarHostState.showSnackbar(getString(R.string.msg_camera_permission_needed))
                    }
                }
            }

        val galleryLauncher =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent(),
            ) { uri ->
                if (uri != null) {
                    viewModel.importImageUri(uri)
                }
            }

        LaunchedEffect(Unit) {
            viewModel.events.collect { event ->
                when (event) {
                    is UiOneShotEvent.ShowMessage -> {
                        snackbarHostState.showSnackbar(event.text)
                    }
                    is UiOneShotEvent.ShareArtifact -> {
                        startActivity(Intent.createChooser(event.intent, getString(R.string.action_share)))
                    }
                }
            }
        }

        Board2CodeTheme(
            themePreference = state.preferences.themePreference,
            dynamicColorEnabled = state.preferences.dynamicColorEnabled,
        ) {
            BoardWorkspaceScreen(
                state = state,
                snackbarHostState = snackbarHostState,
                onOpenSheet = viewModel::openSheet,
                onCloseSheet = viewModel::closeSheet,
                onSelectMode = viewModel::selectMode,
                onCornerDragged = viewModel::updateQuadCorner,
                onResetQuad = viewModel::resetQuad,
                onTogglePreview = viewModel::toggleDewarpedPreview,
                onToggleGlare = viewModel::toggleGlareRemoval,
                onRunLocalScan = viewModel::runLocalOcrScan,
                onRunProAiScan = viewModel::runProAiTopologyParse,
                onCycleSplit = viewModel::cycleSplitFraction,
                onSelectFormat = viewModel::selectFormat,
                onSelectInspectorTab = viewModel::selectInspectorTab,
                onCodeChanged = viewModel::updateEditedCode,
                onAddNode = viewModel::addFlowNode,
                onUpdateNode = viewModel::updateFlowNode,
                onRemoveNode = viewModel::removeFlowNode,
                onUpdateEdgeLabel = viewModel::updateEdgeLabel,
                onAddTableRow = viewModel::addTableRow,
                onUpdateTableCell = viewModel::updateTableCell,
                onRemoveTableRow = viewModel::removeTableRow,
                onCopyCode = viewModel::copyActiveCodeToClipboard,
                onShareCode = viewModel::shareActiveBoardArtifact,
                onSaveBoard = viewModel::saveActiveBoard,
                onExportZip = viewModel::exportBatchZip,
                onExportPdf = viewModel::exportArchitecturePdf,
                onTakePhoto = {
                    val granted =
                        ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.CAMERA,
                        ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        launchCameraSafe()
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                onPickGallery = {
                    runCatching { galleryLauncher.launch("image/*") }
                },
                onLoadSample = viewModel::loadSamplePreset,
                onHistoryQueryChange = viewModel::updateHistoryQuery,
                onSelectSavedBoard = viewModel::loadSavedBoard,
                onDeleteSavedBoard = viewModel::deleteSavedBoard,
                onSelectPlan = { product -> viewModel.purchaseProProduct(this, product) },
                onRestorePurchases = viewModel::restorePurchases,
                onSelectTheme = viewModel::setThemePreference,
                onToggleDynamicColor = viewModel::setDynamicColorEnabled,
                onSelectMermaidTheme = viewModel::setMermaidTheme,
                onToggleDebugPro = viewModel::setDebugProPreview,
                onSignInGoogle = { viewModel.signInWithGoogle(this) },
                onSignOutGoogle = viewModel::signOutCloud,
                onSyncNow = viewModel::syncCloudWorkspace,
                onOpenPrivacyPolicy = {
                    val urlIntent =
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(PRIVACY_POLICY_URL),
                        )
                    runCatching { startActivity(urlIntent) }
                },
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIncomingIntent(intent)
    }

    companion object {
        private const val PRIVACY_POLICY_URL =
            "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#board-2-code"
    }
}
