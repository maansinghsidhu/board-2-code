@file:OptIn(ExperimentalMaterial3Api::class)

package com.northfield.board2code.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schema
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.board2code.R
import com.northfield.board2code.data.cloud.CloudAuthState
import com.northfield.board2code.data.local.ThemePreference
import com.northfield.board2code.data.local.WorkspacePreferences
import com.northfield.board2code.domain.BoardDocument
import com.northfield.board2code.domain.EntitlementState
import com.northfield.board2code.domain.MermaidTheme
import com.northfield.board2code.domain.ProProduct
import com.northfield.board2code.domain.SampleBoardPreset
import com.northfield.board2code.ui.theme.TabularMetricStyle

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CaptureAndSamplesSheet(
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
    onLoadSample: (SampleBoardPreset) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .semantics { testTagsAsResourceId = true }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_capture_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.sheet_capture_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = onTakePhoto,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("btn_take_photo"),
            ) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.capture_take_photo))
            }

            OutlinedButton(
                onClick = onPickGallery,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("btn_pick_gallery"),
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.capture_pick_gallery))
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.capture_samples_header),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )

            SamplePresetRow(
                icon = Icons.Outlined.Schema,
                label = stringResource(R.string.sample_auth_gateway),
                tag = "sample_auth_gateway",
                onClick = { onLoadSample(SampleBoardPreset.AUTH_GATEWAY) },
            )
            SamplePresetRow(
                icon = Icons.Outlined.TableChart,
                label = stringResource(R.string.sample_sprint_capacity),
                tag = "sample_sprint_capacity",
                onClick = { onLoadSample(SampleBoardPreset.SPRINT_CAPACITY) },
            )
            SamplePresetRow(
                icon = Icons.Outlined.AutoAwesome,
                label = stringResource(R.string.sample_microservice_erd),
                tag = "sample_microservice_erd",
                onClick = { onLoadSample(SampleBoardPreset.MICROSERVICE_ERD) },
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SamplePresetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BoardsHistorySheet(
    boards: List<BoardDocument>,
    searchQuery: String,
    isPro: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectBoard: (BoardDocument) -> Unit,
    onDeleteBoard: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<BoardDocument?>(null) }
    val filtered =
        remember(boards, searchQuery) {
            if (searchQuery.isBlank()) {
                boards
            } else {
                boards.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                        it.mode.name.contains(searchQuery, ignoreCase = true)
                }
            }
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .semantics { testTagsAsResourceId = true }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_history_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            if (!isPro) {
                Text(
                    text = stringResource(R.string.history_free_limit_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.history_search_hint)) },
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input"),
            )

            if (filtered.isEmpty()) {
                Text(
                    text = stringResource(R.string.history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(min = 120.dp, max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { item ->
                        Surface(
                            onClick = { onSelectBoard(item) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .testTag("history_item_${item.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text =
                                            "${item.mode.name} · ${item.nodes.size} nodes " +
                                                "· ${item.table.rows.size} rows",
                                        style = TabularMetricStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = { pendingDelete = item },
                                    modifier = Modifier.testTag("delete_board_${item.id}"),
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.action_delete),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    val target = pendingDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = {
                Text(
                    text = stringResource(R.string.history_delete_confirm_title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.history_delete_confirm_body, target.title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteBoard(target.id)
                        pendingDelete = null
                    },
                    modifier =
                        Modifier
                            .semantics { testTagsAsResourceId = true }
                            .testTag("confirm_delete_board"),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDelete = null },
                    modifier =
                        Modifier
                            .semantics { testTagsAsResourceId = true }
                            .testTag("cancel_delete_board"),
                ) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PaywallSheet(
    entitlement: EntitlementState,
    onSelectPlan: (ProProduct) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_paywall_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.sheet_paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (entitlement.isPendingPurchase) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.paywall_pending_notice),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            } else if (entitlement.isPro) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.paywall_active_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            listOf(
                R.string.paywall_feature_ai,
                R.string.paywall_feature_sync,
                R.string.paywall_feature_export,
                R.string.paywall_feature_themes,
            ).forEach { resId ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(stringResource(resId), style = MaterialTheme.typography.bodyMedium)
                }
            }

            entitlement.offerings.forEach { offering ->
                val titleRes =
                    when (offering.product) {
                        ProProduct.MONTHLY -> R.string.paywall_plan_monthly
                        ProProduct.YEARLY -> R.string.paywall_plan_yearly
                        ProProduct.LIFETIME -> R.string.paywall_plan_lifetime
                    }
                val isBest = offering.product.isBestValue
                Surface(
                    onClick = { onSelectPlan(offering.product) },
                    shape = RoundedCornerShape(12.dp),
                    color =
                        if (isBest) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    border =
                        BorderStroke(
                            width = if (isBest) 2.dp else 1.dp,
                            color =
                                if (isBest) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                        ),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("plan_${offering.product.productId}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(titleRes),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                if (isBest) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.paywall_best_value),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${offering.formattedPrice}${offering.product.periodLabel}",
                            style = TabularMetricStyle,
                            color =
                                if (isBest) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SettingsSyncSheet(
    preferences: WorkspacePreferences,
    entitlement: EntitlementState,
    cloudAuth: CloudAuthState,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectMermaidTheme: (MermaidTheme) -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            Text(
                text = stringResource(R.string.settings_appearance),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemePreference.entries.forEach { pref ->
                    val labelRes =
                        when (pref) {
                            ThemePreference.SYSTEM -> R.string.settings_theme_system
                            ThemePreference.LIGHT -> R.string.settings_theme_light
                            ThemePreference.DARK -> R.string.settings_theme_dark
                        }
                    FilterChip(
                        selected = preferences.themePreference == pref,
                        onClick = { onSelectTheme(pref) },
                        label = { Text(stringResource(labelRes)) },
                        modifier = Modifier.testTag("theme_${pref.name.lowercase()}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.settings_dynamic_color), style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = preferences.dynamicColorEnabled,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            Text(
                text = stringResource(R.string.settings_mermaid_theme),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MermaidTheme.entries.forEach { mTheme ->
                    FilterChip(
                        selected = preferences.defaultMermaidTheme == mTheme,
                        onClick = { onSelectMermaidTheme(mTheme) },
                        label = { Text(mTheme.label, maxLines = 1) },
                        modifier = Modifier.testTag("mermaid_theme_${mTheme.name.lowercase()}"),
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_cloud_sync),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )

            if (!cloudAuth.isFirebaseConfigured) {
                Text(
                    text = stringResource(R.string.settings_cloud_unavailable),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (!cloudAuth.isSignedIn) {
                OutlinedButton(
                    onClick = onSignInGoogle,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("btn_google_signin"),
                ) {
                    Text(stringResource(R.string.settings_sign_in_google))
                }
            } else {
                Text(
                    text = cloudAuth.email ?: cloudAuth.uid.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudAuth.isSyncing,
                        modifier =
                            Modifier
                                .weight(1f)
                                .testTag("btn_sync_now"),
                    ) {
                        Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.settings_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOutGoogle,
                        modifier = Modifier.testTag("btn_sign_out"),
                    ) {
                        Text(stringResource(R.string.settings_sign_out))
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_developer_preview),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(R.string.settings_developer_preview_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = entitlement.isDebugPreviewEnabled,
                    onCheckedChange = onToggleDebugPro,
                    modifier = Modifier.testTag("switch_pro_preview"),
                )
            }

            OutlinedButton(
                onClick = onOpenPrivacyPolicy,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("btn_privacy_policy"),
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.settings_privacy_policy))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
