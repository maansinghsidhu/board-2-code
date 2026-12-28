package com.northfield.board2code.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Flare
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.board2code.R
import com.northfield.board2code.domain.CornerQuad
import com.northfield.board2code.domain.NormalizedPoint
import com.northfield.board2code.ui.theme.TabularMetricStyle
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Signature Board2Code Canvas control:
 * Renders the source whiteboard or rectified glare-free bitmap with an interactive
 * 4-point projective homography mesh, magnetic corner reticles, and tnum coordinate readouts.
 */
@Composable
fun DewarpCanvasPane(
    sourceBitmap: Bitmap?,
    dewarpedBitmap: Bitmap?,
    quad: CornerQuad,
    showDewarpedPreview: Boolean,
    glareRemovalEnabled: Boolean,
    isScanning: Boolean,
    isPro: Boolean,
    onCornerDragged: (Int, NormalizedPoint) -> Unit,
    onResetQuad: () -> Unit,
    onTogglePreview: () -> Unit,
    onToggleGlare: () -> Unit,
    onOpenCapture: () -> Unit,
    onRunLocalScan: () -> Unit,
    onRunProAiScan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var activeCornerIdx by remember { mutableIntStateOf(-1) }
    var lastSnapStep by remember { mutableIntStateOf(-1) }

    val activeBmp = if (showDewarpedPreview) dewarpedBitmap ?: sourceBitmap else sourceBitmap
    val activeImageBitmap = remember(activeBmp) { activeBmp?.asImageBitmap() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, outlineColor),
                ) {
                    Text(
                        text = stringResource(R.string.label_skew_metric, quad.skewPercentage()),
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }

                Surface(
                    onClick = onTogglePreview,
                    shape = RoundedCornerShape(8.dp),
                    color =
                        if (showDewarpedPreview) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    border = androidx.compose.foundation.BorderStroke(1.dp, primaryColor.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("toggle_preview_btn"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CropFree,
                            contentDescription = stringResource(R.string.cd_preview_toggle),
                            modifier = Modifier.size(14.dp),
                            tint =
                                if (showDewarpedPreview) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                        )
                        Text(
                            text =
                                stringResource(
                                    if (showDewarpedPreview) {
                                        R.string.label_dewarped_view
                                    } else {
                                        R.string.label_original_view
                                    },
                                ),
                            style = MaterialTheme.typography.labelMedium,
                            color =
                                if (showDewarpedPreview) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onToggleGlare,
                    shape = RoundedCornerShape(8.dp),
                    color =
                        if (glareRemovalEnabled) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    modifier = Modifier.testTag("toggle_glare_btn"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flare,
                            contentDescription = stringResource(R.string.cd_glare_toggle),
                            modifier = Modifier.size(14.dp),
                            tint =
                                if (glareRemovalEnabled) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                        )
                        Text(
                            text =
                                stringResource(
                                    if (glareRemovalEnabled) R.string.label_glare_on else R.string.label_glare_off,
                                ),
                            style = MaterialTheme.typography.labelMedium,
                            color =
                                if (glareRemovalEnabled) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onResetQuad,
                    modifier = Modifier.testTag("reset_quad_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.action_reset_quad),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, outlineColor, RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A))
                    .onSizeChanged { canvasSize = it }
                    .testTag("dewarp_canvas")
                    .pointerInput(showDewarpedPreview, quad) {
                        if (showDewarpedPreview) return@pointerInput
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                val corners = quad.asList()
                                var bestIdx = -1
                                var bestDist = 72f
                                corners.forEachIndexed { idx, pt ->
                                    val d =
                                        hypot(
                                            (pt.x * w - startOffset.x).toDouble(),
                                            (pt.y * h - startOffset.y).toDouble(),
                                        ).toFloat()
                                    if (d < bestDist) {
                                        bestDist = d
                                        bestIdx = idx
                                    }
                                }
                                activeCornerIdx = bestIdx
                            },
                            onDragEnd = {
                                if (activeCornerIdx >= 0) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                activeCornerIdx = -1
                                lastSnapStep = -1
                            },
                            onDragCancel = {
                                activeCornerIdx = -1
                                lastSnapStep = -1
                            },
                            onDrag = { change, dragAmount ->
                                val idx = activeCornerIdx
                                if (idx >= 0) {
                                    change.consume()
                                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                    val cur = quad.asList()[idx]
                                    val next =
                                        NormalizedPoint(
                                            x = cur.x + dragAmount.x / w,
                                            y = cur.y + dragAmount.y / h,
                                        ).clamped()
                                    val snapStep = ((next.x * 20f).roundToInt() * 31) + (next.y * 20f).roundToInt()
                                    if (snapStep != lastSnapStep) {
                                        lastSnapStep = snapStep
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onCornerDragged(idx, next)
                                }
                            },
                        )
                    },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 36.dp.toPx()
                var gx = 0f
                while (gx < size.width) {
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(gx, 0f),
                        end = Offset(gx, size.height),
                        strokeWidth = 1f,
                    )
                    gx += step
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1f,
                    )
                    gy += step
                }

                if (activeImageBitmap != null) {
                    drawImage(
                        image = activeImageBitmap,
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                    )
                }

                if (!showDewarpedPreview) {
                    val corners =
                        quad.asList().map { pt ->
                            Offset(pt.x * size.width, pt.y * size.height)
                        }
                    val quadPath =
                        Path().apply {
                            moveTo(corners[0].x, corners[0].y)
                            lineTo(corners[1].x, corners[1].y)
                            lineTo(corners[2].x, corners[2].y)
                            lineTo(corners[3].x, corners[3].y)
                            close()
                        }

                    drawPath(
                        path = quadPath,
                        color = primaryColor,
                        style = Stroke(width = 2.5.dp.toPx()),
                    )

                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    for (t in listOf(0.33f, 0.66f)) {
                        val topPt = lerpOffset(corners[0], corners[1], t)
                        val botPt = lerpOffset(corners[3], corners[2], t)
                        drawLine(
                            color = secondaryColor.copy(alpha = 0.85f),
                            start = topPt,
                            end = botPt,
                            strokeWidth = 1.4.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                        val leftPt = lerpOffset(corners[0], corners[3], t)
                        val rightPt = lerpOffset(corners[1], corners[2], t)
                        drawLine(
                            color = secondaryColor.copy(alpha = 0.85f),
                            start = leftPt,
                            end = rightPt,
                            strokeWidth = 1.4.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                    }

                    corners.forEachIndexed { idx, center ->
                        val isActive = idx == activeCornerIdx
                        val radius = if (isActive) 14.dp.toPx() else 10.dp.toPx()
                        drawCircle(
                            color = if (isActive) secondaryColor else primaryColor,
                            radius = radius,
                            center = center,
                        )
                        drawCircle(
                            color = Color.White,
                            radius = radius * 0.55f,
                            center = center,
                        )
                    }
                }
            }

            if (activeCornerIdx in 0..3 && !showDewarpedPreview) {
                val activePt = quad.asList()[activeCornerIdx]
                val cx = (activePt.x * 100).roundToInt()
                val cy = (activePt.y * 100).roundToInt()
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xE60F172A),
                    modifier =
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                ) {
                    Text(
                        text = "C${activeCornerIdx + 1} ($cx, $cy)",
                        style = TabularMetricStyle,
                        color = Color(0xFF34D399),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            if (isScanning) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xDC0F172A),
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF60A5FA),
                        )
                        Text(
                            text = stringResource(R.string.label_scanning),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                        )
                    }
                }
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
                onClick = onOpenCapture,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                border = androidx.compose.foundation.BorderStroke(1.dp, outlineColor),
                modifier = Modifier.testTag("capture_sheet_btn"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_capture),
                    maxLines = 1,
                )
            }

            Button(
                onClick = onRunLocalScan,
                modifier = Modifier.testTag("scan_board_btn"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DocumentScanner,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_scan_ocr),
                    maxLines = 1,
                )
            }

            Button(
                onClick = onRunProAiScan,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            if (isPro) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                        contentColor =
                            if (isPro) {
                                MaterialTheme.colorScheme.onSecondary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                    ),
                modifier = Modifier.testTag("ai_topology_btn"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.action_ai_parse),
                    maxLines = 1,
                )
            }
        }
    }
}

private fun lerpOffset(
    a: Offset,
    b: Offset,
    t: Float,
): Offset =
    Offset(
        x = a.x + (b.x - a.x) * t,
        y = a.y + (b.y - a.y) * t,
    )
