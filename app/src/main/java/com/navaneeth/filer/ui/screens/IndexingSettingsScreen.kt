package com.navaneeth.filer.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings as AndroidSettings
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.navaneeth.filer.R
import com.navaneeth.filer.data.model.DownloadState
import com.navaneeth.filer.ui.components.BoldLargeTopBar
import com.navaneeth.filer.ui.components.GroupDivider
import com.navaneeth.filer.ui.components.GroupTitle
import com.navaneeth.filer.ui.components.LocalBottomBarSpace
import com.navaneeth.filer.ui.components.SettingRow
import com.navaneeth.filer.ui.components.SettingsGroup
import com.navaneeth.filer.ui.components.SwitchRow
import com.navaneeth.filer.ui.util.rememberHaptics
import com.navaneeth.filer.ui.viewmodel.LibraryViewModel
import com.navaneeth.filer.ui.viewmodel.SettingsViewModel

@Composable
fun IndexingSettingsScreen(
    library: LibraryViewModel,
    settings: SettingsViewModel,
    onBack: () -> Unit,
    onOpenIndexStatus: () -> Unit,
    onOpenIndexedFiles: () -> Unit,
    onOpenModel: () -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val summary by settings.indexSummary.collectAsState()
    val chargingOnly by settings.chargingOnly.collectAsState()
    val wifiOnly by settings.wifiOnly.collectAsState()
    val powerManager = remember(context) { context.getSystemService(android.os.PowerManager::class.java) }
    var isUnrestricted by remember { mutableStateOf(powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        isUnrestricted = powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
    }
    val downloadState by library.downloadState.collectAsState()

    var confirmClearIndex by remember { mutableStateOf(false) }
    var confirmRemoveModel by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            BoldLargeTopBar(
                title = stringResource(R.string.settings_indexing_perf_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = LocalBottomBarSpace.current + 32.dp)
        ) {
            item { GroupTitle(stringResource(R.string.section_indexing)) }
            item {
                SettingsGroup {
                    IndexProgressRow(summary.ready, summary.total, summary.failed, onClick = onOpenIndexStatus)
                    GroupDivider()
                    SettingRow(
                        icon = Icons.Rounded.FolderOpen,
                        title = stringResource(R.string.indexed_files),
                        onClick = onOpenIndexedFiles,
                        chevron = true
                    )
                    GroupDivider()
                    SettingRow(
                        icon = Icons.Rounded.Memory,
                        title = stringResource(R.string.model_hardware),
                        subtitle = stringResource(R.string.model_hardware_body),
                        onClick = onOpenModel,
                        chevron = true
                    )
                }
            }

            item { GroupTitle(stringResource(R.string.section_general)) }
            item {
                SettingsGroup {
                    SwitchRow(
                        icon = Icons.Rounded.BatteryChargingFull,
                        title = stringResource(R.string.charging_only),
                        checked = chargingOnly,
                        onCheckedChange = { haptics.toggle(it); settings.setChargingOnly(it) }
                    )
                    GroupDivider()
                    SwitchRow(
                        icon = Icons.Rounded.Bolt,
                        title = stringResource(R.string.unrestricted_battery),
                        subtitle = stringResource(R.string.unrestricted_battery_body),
                        checked = isUnrestricted,
                        onCheckedChange = {
                            haptics.toggle(it)
                            if (!isUnrestricted) {
                                try {
                                    val intent = Intent(AndroidSettings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    val intent = Intent(AndroidSettings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                    context.startActivity(intent)
                                }
                            } else {
                                val intent = Intent(AndroidSettings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                context.startActivity(intent)
                            }
                        }
                    )
                    GroupDivider()
                    SwitchRow(
                        icon = Icons.Rounded.Wifi,
                        title = stringResource(R.string.wifi_only),
                        checked = wifiOnly,
                        onCheckedChange = { haptics.toggle(it); settings.setWifiOnly(it) }
                    )
                }
            }

            item { GroupTitle(stringResource(R.string.section_storage)) }
            item {
                SettingsGroup {
                    SettingRow(
                        icon = Icons.Rounded.Refresh,
                        title = stringResource(R.string.rescan_now),
                        onClick = { haptics.confirm(); library.rescan() }
                    )
                    GroupDivider()
                    SettingRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = stringResource(R.string.clear_index),
                        destructive = true,
                        onClick = { confirmClearIndex = true }
                    )
                    if (downloadState is DownloadState.Ready) {
                        GroupDivider()
                        SettingRow(
                            icon = Icons.Rounded.Close,
                            title = stringResource(R.string.remove_model),
                            destructive = true,
                            onClick = { confirmRemoveModel = true }
                        )
                    }
                }
            }
        }
    }

    if (confirmClearIndex) {
        ConfirmDialog(
            title = stringResource(R.string.clear_index_title),
            body = stringResource(R.string.clear_index_body),
            confirm = stringResource(R.string.action_clear),
            onConfirm = { haptics.confirm(); settings.clearIndex(); confirmClearIndex = false },
            onDismiss = { confirmClearIndex = false }
        )
    }
    if (confirmRemoveModel) {
        ConfirmDialog(
            title = stringResource(R.string.remove_model_title),
            body = stringResource(R.string.remove_model_body),
            confirm = stringResource(R.string.action_remove),
            onConfirm = { haptics.confirm(); settings.purgeModel(); confirmRemoveModel = false },
            onDismiss = { confirmRemoveModel = false }
        )
    }
}
